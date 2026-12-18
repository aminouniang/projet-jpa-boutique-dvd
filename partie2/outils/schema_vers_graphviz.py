#!/usr/bin/env python3
"""
Rétro-ingénierie du schéma MySQL généré par Hibernate -> diagramme entité-association
(PNG + PDF), à la manière de MySQL Workbench (Database > Reverse Engineer).

Lit information_schema via le client `mysql` (aucune dépendance Python), produit un
fichier DOT puis l'image avec Graphviz.

Usage : python3 schema_vers_graphviz.py -u root -p motdepasse -o ../diagramme/schema_multi_boutiques
"""
import argparse
import html
import subprocess

SCHEMAS = {  # schéma : (titre, couleur de fond du cadre, couleur des en-têtes)
    "geo": ("geo : adresses", "#E3F4E6", "#5B9E6B"),
    "catalog": ("catalog : catalogue commun", "#E6E3F7", "#6C5FB3"),
    "crm": ("crm : clients", "#E1EEF8", "#3D7DB3"),
    "retail": ("retail : boutiques, stock, ventes", "#F7E4E1", "#B3574A"),
}


def query(args, sql):
    cmd = ["mysql", "-h", args.host, "-P", str(args.port), "-u", args.user, "-N", "-B",
           "--default-character-set=utf8mb4", "-e", sql]
    if args.password:
        cmd.insert(5, f"-p{args.password}")
    out = subprocess.run(cmd, check=True, capture_output=True, text=True).stdout
    return [line.split("\t") for line in out.splitlines() if line]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("-H", "--host", default="localhost")
    parser.add_argument("-P", "--port", default=3306, type=int)
    parser.add_argument("-u", "--user", default="root")
    parser.add_argument("-p", "--password", default="")
    parser.add_argument("-o", "--output", default="schema_multi_boutiques")
    args = parser.parse_args()

    in_list = ",".join(f"'{s}'" for s in SCHEMAS)
    columns = query(args, f"""
        SELECT c.table_schema, c.table_name, c.column_name, c.column_type, c.is_nullable, c.column_key
        FROM information_schema.columns c
        JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name
        WHERE c.table_schema IN ({in_list}) AND t.table_type = 'BASE TABLE'
        ORDER BY c.table_schema, c.table_name, c.ordinal_position""")
    fks = query(args, f"""
        SELECT k.table_schema, k.table_name, k.column_name, k.referenced_table_schema, k.referenced_table_name
        FROM information_schema.key_column_usage k
        WHERE k.table_schema IN ({in_list}) AND k.referenced_table_name IS NOT NULL""")
    uniques = {(s, t, c) for s, t, c in query(args, f"""
        SELECT s.table_schema, s.table_name, s.column_name FROM information_schema.statistics s
        WHERE s.table_schema IN ({in_list}) AND s.non_unique = 0 AND s.index_name <> 'PRIMARY'""")}
    fk_cols = {(s, t, c) for s, t, c, _, _ in fks}

    tables = {}
    for schema, table, col, ctype, nullable, key in columns:
        tables.setdefault((schema, table), []).append((col, ctype, nullable, key))

    audit = {"version", "created_at", "updated_at"}
    lines = ['digraph schema {',
             '  graph [rankdir=LR, splines=true, overlap=false, nodesep=0.5, ranksep=1.4, newrank=true, fontname="Helvetica", '
             'labelloc=t, fontsize=22, label="Nouveau modèle multi-boutiques : schéma généré par Hibernate\\n'
             '(colonnes version / created_at / updated_at présentes dans chaque table, masquées pour la lisibilité)\\n\\n"];',
             '  node [shape=plain, fontname="Helvetica", fontsize=10];',
             '  edge [color="#55555599", arrowhead=crow, arrowtail=teetee, dir=both, penwidth=1.2];']
    for schema, (title, bg, head) in SCHEMAS.items():
        lines.append(f'  subgraph cluster_{schema} {{ label="{title}"; style="rounded,filled"; '
                     f'fillcolor="{bg}"; color="{head}"; fontsize=14; fontcolor="{head}";')
        for (s, table), cols in sorted(tables.items()):
            if s != schema:
                continue
            rows = [f'<tr><td colspan="2" bgcolor="{head}"><font color="white"><b>{table}</b></font></td></tr>']
            for col, ctype, nullable, key in cols:
                if col in audit:
                    continue
                icon = "🔑 " if key == "PRI" else ("🔗 " if (s, table, col) in fk_cols else "")
                name = f"<b>{html.escape(col)}</b>" if key == "PRI" else html.escape(col)
                if nullable == "NO" and key != "PRI":
                    name += " *"
                if (s, table, col) in uniques:
                    name += " (U)"
                rows.append(f'<tr><td align="left" port="{col}">{icon}{name}</td>'
                            f'<td align="left"><font color="#666666">{html.escape(ctype)}</font></td></tr>')
            lines.append(f'    "{s}.{table}" [label=<<table border="0" cellborder="1" cellspacing="0" '
                         f'cellpadding="3" bgcolor="white">{"".join(rows)}</table>>];')
        lines.append('  }')
    for s, t, c, rs, rt in fks:
        lines.append(f'  "{s}.{t}" -> "{rs}.{rt}" [arrowhead=teetee, arrowtail=crow, tooltip="{t}.{c} -> {rt}.id"];')
    lines.append('  legend [label=<<table border="0" cellborder="0" cellspacing="2"><tr><td align="left">'
                 '🔑 clé primaire   🔗 clé étrangère   * NOT NULL   (U) contrainte d\'unicité   '
                 '-&lt; plusieurs   ⊣ un</td></tr></table>>];')
    lines.append('}')

    dot_file = args.output + ".dot"
    with open(dot_file, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    for fmt in ("png", "pdf"):
        extra = ["-Gdpi=150"] if fmt == "png" else []
        subprocess.run(["dot", f"-T{fmt}", *extra, dot_file, "-o", f"{args.output}.{fmt}"], check=True)
    print(f"{len(tables)} tables, {len(fks)} clés étrangères -> {args.output}.png / .pdf")


if __name__ == "__main__":
    main()

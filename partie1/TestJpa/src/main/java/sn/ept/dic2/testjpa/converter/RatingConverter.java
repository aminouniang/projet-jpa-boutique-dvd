package sn.ept.dic2.testjpa.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.ept.dic2.testjpa.entity.Rating;

/**
 * Colonne MySQL ENUM('G','PG','PG-13','R','NC-17') &lt;-&gt; enum Java.
 * Nécessaire car "PG-13" et "NC-17" ne sont pas des identifiants Java valides :
 * {@code @Enumerated(EnumType.STRING)} ne peut pas les représenter.
 */
@Converter(autoApply = true)
public class RatingConverter implements AttributeConverter<Rating, String> {

    @Override
    public String convertToDatabaseColumn(Rating rating) {
        return rating == null ? null : rating.getCode();
    }

    @Override
    public Rating convertToEntityAttribute(String code) {
        return code == null ? null : Rating.fromCode(code);
    }
}

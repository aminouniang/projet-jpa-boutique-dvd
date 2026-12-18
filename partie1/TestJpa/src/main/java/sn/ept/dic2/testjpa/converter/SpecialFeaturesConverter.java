package sn.ept.dic2.testjpa.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.ept.dic2.testjpa.entity.SpecialFeature;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Colonne MySQL SET('Trailers','Commentaries','Deleted Scenes','Behind the Scenes')
 * &lt;-&gt; {@code Set<SpecialFeature>}. MySQL renvoie un SET sous forme de chaîne
 * "Trailers,Deleted Scenes".
 */
@Converter
public class SpecialFeaturesConverter implements AttributeConverter<Set<SpecialFeature>, String> {

    @Override
    public String convertToDatabaseColumn(Set<SpecialFeature> features) {
        if (features == null || features.isEmpty()) {
            return null;
        }
        return features.stream().map(SpecialFeature::getLabel).collect(Collectors.joining(","));
    }

    @Override
    public Set<SpecialFeature> convertToEntityAttribute(String value) {
        Set<SpecialFeature> features = EnumSet.noneOf(SpecialFeature.class);
        if (value != null && !value.isBlank()) {
            Arrays.stream(value.split(",")).map(SpecialFeature::fromLabel).forEach(features::add);
        }
        return features;
    }
}

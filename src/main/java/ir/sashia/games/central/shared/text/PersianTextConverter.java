package ir.sashia.games.central.shared.text;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Normalizes Arabic yeh and kaf only on fields explicitly marked for Persian text. */
@Converter(autoApply = false)
public class PersianTextConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String value) {
        return value == null ? null : value.replace('ي', 'ی').replace('ك', 'ک');
    }

    @Override
    public String convertToEntityAttribute(String value) {
        return value;
    }
}

package org.dependencytrack.resources.custom.core;


import org.dependencytrack.resources.custom.common.FieldValueMapper;

import java.util.List;

public class PayloadBuilder {

    static String buildPayload(List<FieldValueMapper> fieldValueMapperList) {
        StringBuilder payload = new StringBuilder("[\n");

        for (FieldValueMapper fieldValueMapper : fieldValueMapperList) {
            String field = fieldValueMapper.fieldName();
            String value = fieldValueMapper.fieldValue();

            payload.append("  {\"op\": \"add\", \"path\": \"/fields/").append(field).append("\", \"value\": \"").append(value).append("\"},\n");
        }

        payload.deleteCharAt(payload.lastIndexOf(","));
        payload.append("]");

        return payload.toString();
    }
}

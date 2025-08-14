package com.spear.avipoker.web.rest.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spear.avipoker.web.rest.errors.InternalServerErrorException;

/**
 * Created by Igor on 3/3/20.
 */
public class JsonConverterUtil<T> {

    public T extractDataFromJSON(String  json, Class<T> classType) throws InternalServerErrorException {

        try {
            ObjectMapper mapper = new ObjectMapper();

            T obj = mapper.readValue(json, classType);
            return obj;
        } catch (Exception ex) {
            throw new InternalServerErrorException("Error in converting string to game data object", ex);
        }

    }

    public String convertObjectToJson(Object object)  throws InternalServerErrorException {

        if (object==null) return "null";//mozda treba da vrati prazan

        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(object);
        } catch (JsonProcessingException ex) {
            throw new InternalServerErrorException("Error in converting ob ject to json", ex);
        }

    }

}
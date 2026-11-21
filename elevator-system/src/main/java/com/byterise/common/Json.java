package com.byterise.common;

import com.fasterxml.jackson.core.JsonProcessingException;

import com.fasterxml.jackson.databind.DeserializationFeature;

import com.fasterxml.jackson.databind.ObjectMapper;


public final class Json {
    private Json() {
    }
    private static final ObjectMapper Mapper = new ObjectMapper() .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
    .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);
    public static String toJson(Object obj){
        try{
            return Mapper.writeValueAsString(obj);
        }catch (JsonProcessingException e){
            throw new IllegalStateException("Η μετατροπή απέτυχε");
        }
    }
    public static  <T> T fromJson(String json, Class<T> type){
        try{
            return Mapper.readValue( json, type);
        }catch(JsonProcessingException  e){
            throw new IllegalArgumentException("Άκυρο JSON ή λείπει πεδίο");
        }
    }
}
package com.spear.avipoker.web.rest.util;

import com.spear.avipoker.config.ApplicationProperties;
import com.spear.avipoker.service.util.HashUtil;
import com.spear.avipoker.service.util.XORCrypt;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Created by Igor on 1/10/20.
 */
public class CustomRequestVerifier<T>  {

    static final String MESSAGE = "Something went wrong";

    public  T verifyAndExtractData(HttpServletRequest request, String bodyUri, Class<T> bodyClassType, ApplicationProperties applicationProperties) throws Exception {

        //first veirify sid
        String sid = request.getHeader("sid");
        if (sid==null || sid.isEmpty() || sid.length()<4) throw new Exception(MESSAGE);

        //check request hmac sig
        String requestHmac = request.getHeader("sig");
        if (requestHmac==null || requestHmac.isEmpty() || requestHmac.length()<4)  throw new Exception(MESSAGE);


        //verify body is not empty
        if (bodyUri==null || bodyUri.isEmpty() || bodyUri.length()<4)  throw new Exception(MESSAGE);

        //decode from HTMl encoding to get utf8 bytes
        String body = URLDecoder.decode(bodyUri, StandardCharsets.UTF_8.name());

        String json = "";
        if (applicationProperties.getCustomHttpEncryption() == false){
            //used only in performance testing, to simplify Gatling scripts. Javascript part has to be modified manually
            json = body;
        }
        else {
            //decrypt body to json
            json = XORCrypt.decrypt(body, sid);
        }


        //now verify HMAC signature (json is signed in javascript), disabled only for Gatling testing
        if (applicationProperties.getCheckHttpRequestHmacSignature() == true) {
            String hmac = HashUtil.getHmac_int255_Base64(json, sid);
            if (hmac.equals(requestHmac) == false) throw new Exception(MESSAGE);
        }

        //everything is fine deserialize object
        JsonConverterUtil<T> jsonConverterUtil = new JsonConverterUtil<>();
        T obj = jsonConverterUtil.extractDataFromJSON(json, bodyClassType);
        //T obj =  extractDataFromJSON(json, bodyClassType);

        return obj;

    }



// moved to json converter util
//    public  T extractDataFromJSON(String  json, Class<T> classType) throws InternalServerErrorException {
//
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//            T obj = mapper.readValue(json, classType);
//            return obj;
//        } catch (Exception ex) {
//            throw new InternalServerErrorException("Error in converting string to game data object", ex);
//        }
//
//    }
}

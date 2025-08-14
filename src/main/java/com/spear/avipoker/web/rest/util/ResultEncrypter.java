package com.spear.avipoker.web.rest.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spear.avipoker.config.ApplicationProperties;
import com.spear.avipoker.service.dto.EncryptedResponseDTO;
import com.spear.avipoker.service.util.XORCrypt;

import java.net.URLEncoder;

/**
 * Created by Igor on 1/21/20.
 */
public class ResultEncrypter {

    public static EncryptedResponseDTO encrypt(Object data, String keySid, ApplicationProperties applicationProperties) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(data);

        if (applicationProperties.getCustomHttpEncryption() == false){
            //this is used for performance testing, to simplify Gatling scrupts
            return new EncryptedResponseDTO(json);
        }
        else {
            String utfEncrypted =  XORCrypt.encrypt(json,keySid);
            String urlEncrypted = URLEncoder.encode(utfEncrypted, "UTF-8");
            return new EncryptedResponseDTO(urlEncrypted);

        }



    }
}

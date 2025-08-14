package com.spear.avipoker.config;

/**
 * Created by Igor on 2/4/20.
 */
import com.sun.org.apache.xpath.internal.operations.Bool;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.web.cors.CorsConfiguration;

/**
 * Properties specific to Casino Admin Server.
 * <p>
 * Properties are configured in the application.yml file.
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {

//    private String securityAuthenticationJwtBase64Secret;
//    private Long   securityAuthenticationJwtTokenValidityInSeconds;
//    private Long   securityAuthenticationJwtTokenValidityInSecondsForRememberMe;

    private final Security security = new Security();

    private final CorsConfiguration cors = new CorsConfiguration();

    public Security getSecurity() {
        return security;
    }

    public CorsConfiguration getCors() {
        return cors;
    }

    private Boolean customHttpEncryption;

    private Boolean checkHttpRequestHmacSignature;

    private Boolean isSuperAdmin;

    private Boolean appleMode;

    private String appleManagerLogin;

    public static class Security
    {
        private final Authentication authentication = new Authentication();

        public Authentication getAuthentication() {
            return authentication;
        }

        public static class Authentication
        {
            private final Jwt jwt = new Jwt();

            public Jwt getJwt() {
                return jwt;
            }

            public static class Jwt
            {
                private String test;
                private  String base64secret;
                private  Long   tokenValidityInSeconds;
                private  Long   tokenValidityInSecondsForRememberMe;

                public String getTest() {
                return test;
            }

                public void setTest(String test) {
                this.test = test;
            }

                public String getBase64secret() {
                return base64secret;
            }

                public void setBase64secret(String base64secret) {
                this.base64secret = base64secret;
            }

                public Long getTokenValidityInSeconds() {
                return tokenValidityInSeconds;
            }

                public void setTokenValidityInSeconds(Long tokenValidityInSeconds) {
                this.tokenValidityInSeconds = tokenValidityInSeconds;
            }

                public Long getTokenValidityInSecondsForRememberMe() {
                return tokenValidityInSecondsForRememberMe;
            }

                public void setTokenValidityInSecondsForRememberMe(Long tokenValidityInSecondsForRememberMe) {
                this.tokenValidityInSecondsForRememberMe = tokenValidityInSecondsForRememberMe;
            }
            }
        }



    }

    public Boolean getIsSuperAdmin() {
        return isSuperAdmin;
    }

    public void setIsSuperAdmin(Boolean superAdmin) {
        isSuperAdmin = superAdmin;
    }

    public Boolean getAppleMode() {
        return appleMode;
    }

    public void setAppleMode(Boolean appleMode) {
        this.appleMode = appleMode;
    }

    public String getAppleManagerLogin() {
        return appleManagerLogin;
    }

    public void setAppleManagerLogin(String appleManagerLogin) {
        this.appleManagerLogin = appleManagerLogin;
    }

    public Boolean getCustomHttpEncryption() {
        return customHttpEncryption;
    }

    public void setCustomHttpEncryption(Boolean customHttpEncryption) {
        this.customHttpEncryption = customHttpEncryption;
    }

    public Boolean getCheckHttpRequestHmacSignature() {
        return checkHttpRequestHmacSignature;
    }

    public void setCheckHttpRequestHmacSignature(Boolean checkHttpRequestHmacSignature) {
        this.checkHttpRequestHmacSignature = checkHttpRequestHmacSignature;
    }

    //    public String getSecurityAuthenticationJwtBase64Secret() {
//        return securityAuthenticationJwtBase64Secret;
//    }
//
//    public void setSecurityAuthenticationJwtBase64Secret(String securityAuthenticationJwtBase64Secret) {
//        this.securityAuthenticationJwtBase64Secret = securityAuthenticationJwtBase64Secret;
//    }
//
//    public Long getSecurityAuthenticationJwtTokenValidityInSeconds() {
//        return securityAuthenticationJwtTokenValidityInSeconds;
//    }
//
//    public void setSecurityAuthenticationJwtTokenValidityInSeconds(Long securityAuthenticationJwtTokenValidityInSeconds) {
//        this.securityAuthenticationJwtTokenValidityInSeconds = securityAuthenticationJwtTokenValidityInSeconds;
//    }
//
//    public Long getSecurityAuthenticationJwtTokenValidityInSecondsForRememberMe() {
//        return securityAuthenticationJwtTokenValidityInSecondsForRememberMe;
//    }
//
//    public void setSecurityAuthenticationJwtTokenValidityInSecondsForRememberMe(Long securityAuthenticationJwtTokenValidityInSecondsForRememberMe) {
//        this.securityAuthenticationJwtTokenValidityInSecondsForRememberMe = securityAuthenticationJwtTokenValidityInSecondsForRememberMe;
//    }
}

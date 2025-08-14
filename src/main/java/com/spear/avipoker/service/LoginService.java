package com.spear.avipoker.service;

import com.spear.avipoker.domain.enumeration.LoginType;
import com.spear.avipoker.web.rest.util.JWTToken;
import com.spear.avipoker.web.rest.vm.LoginVM;

public interface LoginService {

    String authenticate(LoginVM loginVM, LoginType type, String ip) throws Exception;
}

//package com.service;
//
//import org.springframework.stereotype.Service;
//
//@Service
//	public class TwoFactorService {
//	    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();
//
//	    public String generateSecret() {
//	        return gAuth.createCredentials().getKey();
//	    }
//
//	    public boolean verify(String secret, int code) {
//	        return gAuth.authorize(secret, code);
//	    }
//
//	    // Optionally produce otpauth URL for QR:
//	    public String getOtpAuthUrl(String appName, String username, String secret) {
//	        return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s", appName, username, secret, appName);
//	    }
//	}
//
//




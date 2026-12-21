package com.shopeinfach.common.exception;

public class GuestCartExpiredException extends RuntimeException{
    public GuestCartExpiredException() {
        super("Guest cart has expired");
    }
}

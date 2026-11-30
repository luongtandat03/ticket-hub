/*
 * @ (#) NotFoundException.java       1.0     11/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */
package vn.tphcm.ddd.application.exception;

/*
 * @author: Luong Tan Dat
 * @date: 11/21/2026
 */

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}

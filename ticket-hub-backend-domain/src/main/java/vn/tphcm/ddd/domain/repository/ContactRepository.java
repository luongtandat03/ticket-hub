/*
 * @ (#) ContactRepository.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.repository;

import vn.tphcm.ddd.domain.model.Contact;

/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */
public interface ContactRepository {
    Contact save(Contact message);
}

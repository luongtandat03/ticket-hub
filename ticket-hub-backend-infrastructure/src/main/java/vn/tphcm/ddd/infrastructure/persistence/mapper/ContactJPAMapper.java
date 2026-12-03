/*
 * @ (#) ContactJPAMapper.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import org.springframework.data.jpa.repository.JpaRepository;
import vn.tphcm.ddd.domain.model.Contact;

public interface ContactJPAMapper extends JpaRepository<Contact, String> {
}

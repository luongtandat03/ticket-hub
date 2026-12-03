/*
 * @ (#) ContactInfraRepository.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.Contact;
import vn.tphcm.ddd.domain.repository.ContactRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.ContactJPAMapper;

@Repository
@RequiredArgsConstructor
public class ContactInfraRepository implements ContactRepository {
    private final ContactJPAMapper contactJPAMapper;

    @Override
    public Contact save(Contact message) {
        return contactJPAMapper.save(message);
    }
}

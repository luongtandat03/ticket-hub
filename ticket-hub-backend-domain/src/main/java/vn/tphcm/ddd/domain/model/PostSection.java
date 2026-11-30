/*
 * @ (#) PostSection.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */
package vn.tphcm.ddd.domain.model;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import java.util.List;

public record PostSection(String id, String toc, String title, String date, String image, List<String> paragraphs) {
}

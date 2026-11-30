CREATE DATABASE IF NOT EXISTS tickethub
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_unicode_ci;

-- 1. ticket table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_ticket_item`
(
    `id`                VARCHAR(36) NOT NULL COMMENT 'Primary key',
    `name`              VARCHAR(50) NOT NULL COMMENT 'Ticket title',
    `description`       TEXT COMMENT 'Ticket description',
    `stock_initial`     INT(11)     NOT NULL DEFAULT 0 COMMENT 'Initial stock quantity (e.g., 1000 tickets)',
    `stock_available`   INT(11)     NOT NULL DEFAULT 0 COMMENT 'Current available stock (e.g., 900 tickets)',
    `is_stock_prepared` BOOLEAN     NOT NULL DEFAULT 0 COMMENT 'Indicates if stock is pre-warmed (0/1)',
    `price_original`    BIGINT(20)  NOT NULL COMMENT 'Original ticket price',
    `price_flash`       BIGINT(20)  NOT NULL COMMENT 'Discounted price during flash sale',
    `sale_start_time`   DATETIME    NOT NULL COMMENT 'Flash sale start time',
    `sale_end_time`     DATETIME    NOT NULL COMMENT 'Flash sale end time',
    `status`            INT(11)     NOT NULL DEFAULT 0 COMMENT 'Ticket status (e.g., active/inactive)',
    `activity_id` VARCHAR(36) NOT NULL COMMENT 'ID of associated activity',
    `updated_at`        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Timestamp of the last update',
    `created_at`        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp',
    PRIMARY KEY (`id`),
    KEY `idx_end_time` (`sale_end_time`),
    KEY `idx_start_time` (`sale_start_time`),
    KEY `idx_status` (`status`),
    KEY `idx_activity_id` (`activity_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Table for ticket details';

-- 2. ticket detail (item) table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_ticket`
(
    `id`          VARCHAR(36)  NOT NULL COMMENT 'Primary key',
    `name`        VARCHAR(50)  NOT NULL COMMENT 'ticket name',
    `description` TEXT COMMENT 'ticket description',
    `start_time`  DATETIME     NOT NULL COMMENT 'ticket sale start time',
    `end_time`    DATETIME     NOT NULL COMMENT 'ticket sale end time',
    `artist`      VARCHAR(36)  NOT NULL COMMENT 'Artist of concerts',
    `city`        VARCHAR(36)  NOT NULL COMMENT 'City of concerts',
    `image_url`   VARCHAR(255) NOT NULL COMMENT 'url image',
    `status`      INT(11)      NOT NULL DEFAULT 0 COMMENT 'ticket sale activity status',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Last update time',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    KEY `idx_end_time` (`end_time`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'ticket table';

-- -- INSERT MOCK DATA
-- -- Insert data into `ticket` table
INSERT INTO `tickethub`.`tbl_ticket` (`id`, `name`, `description`, `artist`, `city`, `image_url`,
                                      `start_time`, `end_time`, `status`, `updated_at`, `created_at`)
VALUES ('550e8400-e29b-41d4-a716-446655440000', 'Đợt Mở Bán Vé Ngày 12/12', 'Sự kiện mở bán vé đặc biệt cho ngày 12/12',
        'Adele', 'London',
        'https://tickethub-images-sozuji.s3.ap-southeast-1.amazonaws.com/tickets/550e8400-e29b-41d4-a716-446655440000/40ccea6d-6ba3-46f0-889f-510605238928.jpg',
        '2024-12-12 00:00:00', '2024-12-12 23:59:59', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('6ba7b810-9dad-41d1-80b4-00c04fd430c8', 'Đợt Mở Bán Vé Ngày 01/01',
        'Sự kiện mở bán vé cho ngày đầu năm mới 01/01',
        'Taylor Swift', 'Manchester', '/images/landing/concerts/time-2.jpg',
        '2025-01-01 00:00:00', '2025-01-01 23:59:59', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- -- Insert data into `ticket_item` table corresponding to each event in `ticket` table
INSERT INTO `tickethub`.`tbl_ticket_item` (`id`, `name`, `description`, `stock_initial`, `stock_available`,
                                           `is_stock_prepared`, `price_original`, `price_flash`, `sale_start_time`,
                                           `sale_end_time`, `status`, `activity_id`, `updated_at`, `created_at`)
VALUES
    -- Ticket items for the 12/12 event
    ('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'Vé Sự Kiện 12/12 - Hạng Phổ Thông', 'Vé phổ thông cho sự kiện ngày 12/12',
     1000, 1000, 0, 100000, 10000, '2024-12-12 00:00:00', '2024-12-12 23:59:59', 1,
     '550e8400-e29b-41d4-a716-446655440000', CURRENT_TIMESTAMP,
     CURRENT_TIMESTAMP),
    ('7d444840-9dc0-11d1-b245-5ffdce74fad2', 'Vé Sự Kiện 12/12 - Hạng VIP', 'Vé VIP cho sự kiện ngày 12/12', 500, 500,
     0, 200000, 15000, '2024-12-12 00:00:00', '2024-12-12 23:59:59', 1, '550e8400-e29b-41d4-a716-446655440000',
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- Ticket items for the 01/01 event
    ('9f8c7d6e-5b4a-4321-9c8d-7e6f5a4b3c2d', 'Vé Sự Kiện 01/01 - Hạng Phổ Thông', 'Vé phổ thông cho sự kiện ngày 01/01',
     2000, 2000, 0, 100000, 10000, '2025-01-01 00:00:00', '2025-01-01 23:59:59', 1,
     '6ba7b810-9dad-41d1-80b4-00c04fd430c8', CURRENT_TIMESTAMP,
     CURRENT_TIMESTAMP),
    ('3f2504e0-4f89-41d3-9a0c-0305e82c3301', 'Vé Sự Kiện 01/01 - Hạng VIP', 'Vé VIP cho sự kiện ngày 01/01', 1000, 1000,
     0, 200000, 15000, '2025-01-01 00:00:00', '2025-01-01 23:59:59', 1, '6ba7b810-9dad-41d1-80b4-00c04fd430c8',
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 3. order queue table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_order_queue`
(
    id           VARCHAR(36)  NOT NULL PRIMARY KEY,
    token        VARCHAR(38)  NOT NULL UNIQUE,
    ticket_id    VARCHAR(36)  NOT NULL,
    quantity     INT          NOT NULL,
    user_id      VARCHAR(36)  NOT NULL,
    status       TINYINT      NOT NULL DEFAULT 0,
    order_number VARCHAR(64)  NULL,
    message      VARCHAR(255) NULL,
    created_at   DATETIME              DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME              DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4. Outbox Event
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_outbox_event`
(
    id           VARCHAR(36) NOT NULL PRIMARY KEY,
    aggregate_id VARCHAR(38) NOT NULL COMMENT 'Token của order — dùng để idempotency check phía consumer',
    event_type   VARCHAR(64) NOT NULL COMMENT 'Loại event, ví dụ: ORDER_PLACED',
    payload      TEXT        NOT NULL COMMENT 'JSON của PlaceOrderMQMessage',
    status       TINYINT     NOT NULL DEFAULT 0 COMMENT '0=PENDING, 1=PUBLISHED',
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at DATETIME    NULL COMMENT 'Thời điểm Kafka Broker ACK thành công',
    INDEX `idx_status_created` (status, created_at),
    INDEX `idx_status_type_created` (status, event_type, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Outbox event table — đảm bảo atomicity giữa DB write và Kafka publish';

-- 5. idempotency_key table - consumer gate
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_idempotency_key`
(
    token      VARCHAR(38) NOT NULL PRIMARY KEY COMMENT 'Unique token từ PlaceOrderMQMessage',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời điểm consumer nhận lần đầu',
    expired_at DATETIME    NOT NULL COMMENT 'TTL — dùng cho cleanup job',
    INDEX idx_idempotency_expires_at (expired_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Idempotency gate — INSERT IGNORE prevents duplicate processing';

-- 6. user table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_user`
(
    id           VARCHAR(36)  NOT NULL PRIMARY KEY,
    username     VARCHAR(255) NOT NULL UNIQUE,
    email        VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(10) NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0=PENDING, 1=ACTIVE, 2=DELETED',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_id (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Table for user';

# INSERT INTO `tickethub`.`tbl_user`(id, username, email, phone_number, password, created_at, updated_at)
# VALUES (``);

-- 7. role table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_role`
(
    `id`         VARCHAR(36)  NOT NULL PRIMARY KEY,
    `name`       VARCHAR(30)  NOT NULL COMMENT 'Tên vai trò',
    `key`        VARCHAR(100) NOT NULL COMMENT 'Chuỗi định danh vai trò',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Table for role';

INSERT INTO `tickethub`.tbl_role (id, name, `key`, created_at, updated_at)
VALUES ('01a105ff-97f5-77e8-9df7-8e0ff3338c04', 'admin', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('01a105ff-b296-7120-9674-a36228395518', 'member', 'MEMBER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('01a109f8-430b-74da-a56e-c68df7676a9e', 'guest', 'GUEST', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 8. permission table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_permission`
(
    id              VARCHAR(36)  NOT NULL PRIMARY KEY,
    permission_name VARCHAR(30)  NOT NULL COMMENT 'Tên quyền',
    permission_key  VARCHAR(100) NOT NULL COMMENT 'Chuỗi định danh quyền',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Table for permission';

-- 9. user_role table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_user_has_role`
(
    `user_id` VARCHAR(36) NOT NULL COMMENT 'ID người dùng',
    `role_id` VARCHAR(36) NOT NULL COMMENT 'ID vai trò',
    PRIMARY KEY (user_id, role_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Bảng liên kết user với role';

-- 10. role_permission table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_role_has_permission`
(
    `role_id`       VARCHAR(36) NOT NULL COMMENT 'ID vai trò',
    `permission_id` VARCHAR(36) NOT NULL COMMENT 'ID quyền',
    PRIMARY KEY (role_id, permission_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Bảng liên kết role với permission';

-- 11. payment transaction table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_payment_transaction`
(
    `id`                     VARCHAR(36)    NOT NULL,
    `payment_id`             VARCHAR(64)    NOT NULL COMMENT 'Mã thanh toán duy nhất (UUID)',
    `order_number`           VARCHAR(64)    NOT NULL COMMENT 'Liên kết với bảng Order',
    `user_id`                VARCHAR(36)    NOT NULL,

    `amount`                 DECIMAL(16, 3) NOT NULL COMMENT 'Số tiền thanh toán',
    `discount_code`          VARCHAR(32)    NULL COMMENT 'Discount taken off amount',
    `payment_method`         VARCHAR(20)    NOT NULL COMMENT 'VNPAY, MOMO, LINKED_BANK...',
    `payment_status`         TINYINT        NOT NULL DEFAULT 0 COMMENT '0:INIT, 1:IN_PROGRESS, 2:SUCCESS, 3:FAILED',

    `gateway_transaction_id` VARCHAR(100)   NULL COMMENT 'Mã từ phía Ngân hàng trả về',
    `payment_url`            TEXT           NULL COMMENT 'Link thanh toán trả về cho User',
    `create_date`            VARCHAR(16)    NOT NULL COMMENT 'Thời gian tạo link url được vnpay gửi',

    `updated_at`             DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_at`             DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_id` (`payment_id`),
    KEY `idx_order_number` (`order_number`),
    KEY `idx_user_id` (`user_id`),
    INDEX idx_status_created (payment_status, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='Bảng ghi nhận lịch sử thanh toán';

-- 12. Ticket show table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_ticket_show`
(
    `id`         VARCHAR(36) NOT NULL,
    `ticket_id`  VARCHAR(36) NOT NULL COMMENT 'tbl_ticket.id',
    `start_time` DATETIME    NOT NULL,
    `status`     TINYINT     NOT NULL DEFAULT 1,
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_ticket_start` (`ticket_id`, `start_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Show times of a ticket';

-- 13. Seat in show table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_show_seat`
(
    `id`             VARCHAR(36) NOT NULL,
    `show_id`        VARCHAR(36) NOT NULL,
    `ticket_item_id` VARCHAR(36) NOT NULL COMMENT 'Ticket class, so also the price',
    `section`        VARCHAR(20) NOT NULL,
    `row_label`      VARCHAR(5)  NOT NULL,
    `seat_number`    INT         NOT NULL,
    `status`         TINYINT     NOT NULL DEFAULT 0 COMMENT '0=FREE, 1=HELD, 2=SOLD',
    `hold_id`        VARCHAR(36) NULL,
    `held_by`        VARCHAR(36) NULL COMMENT 'tbl_user.id',
    `held_until`     DATETIME    NULL,
    `order_number`   VARCHAR(64) NULL COMMENT 'Set when the hold became an order',
    `created_at`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_show_seat` (`show_id`, `section`, `row_label`, `seat_number`),
    KEY `idx_hold` (`hold_id`),
    KEY `idx_order_number` (`order_number`),
    KEY `idx_show_held_by` (`show_id`, `held_by`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Seats of a show';

-- 14. Table post
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_post`
(
    `id`            VARCHAR(36)  NOT NULL,
    `slug`          VARCHAR(150) NOT NULL,
    `title`         VARCHAR(150) NOT NULL,
    `subtitle`      VARCHAR(255) NULL,
    `excerpt`       VARCHAR(500) NULL,
    `cover_url`     VARCHAR(500) NULL,
    `author_name`   VARCHAR(100) NULL,
    `author_avatar` VARCHAR(500) NULL,
    `read_minutes`  INT          NOT NULL DEFAULT 1,
    `sections`      JSON         NULL COMMENT '[{id, toc, title, date, image, paragraphs[]}]',
    `view_count`    BIGINT       NOT NULL DEFAULT 0,
    `published_at`  DATETIME     NULL,
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '0=DRAFT, 1=PUBLISHED',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_slug` (`slug`),
    KEY `idx_status_published` (`status`, `published_at`),
    KEY `idx_status_views` (`status`, `view_count`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Blog posts';

-- 15. Review Table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_review`
(
    `id`         VARCHAR(36)   NOT NULL,
    `user_id`    VARCHAR(36)   NULL COMMENT 'NULL when sent without logging in',
    `name`       VARCHAR(100)  NOT NULL,
    `email`      VARCHAR(255)  NOT NULL,
    `rating`     TINYINT       NOT NULL,
    `comment`    VARCHAR(1000) NOT NULL,
    `status`     TINYINT       NOT NULL DEFAULT 0 COMMENT '0=WAITING, 1=SHOWN',
    `created_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status_created` (`status`, `created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Visitor reviews';

-- 16. Contact Message Table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_contact_message`
(
    `id`         VARCHAR(36)   NOT NULL,
    `name`       VARCHAR(100)  NOT NULL,
    `email`      VARCHAR(255)  NOT NULL,
    `phone`      VARCHAR(20)   NULL,
    `message`    VARCHAR(2000) NOT NULL,
    `created_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_created` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Contact Us messages';

-- 17. Newsletter Subscriber Table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_newsletter_subscriber`
(
    `id`         VARCHAR(36)  NOT NULL,
    `email`      VARCHAR(255) NOT NULL COMMENT 'Lower case',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Mailing list';

-- 18. Discount Table
CREATE TABLE IF NOT EXISTS `tickethub`.`tbl_discount_code`
(
    `id`          VARCHAR(36) NOT NULL,
    `code`        VARCHAR(32) NOT NULL COMMENT 'Upper case',
    `percent_off` INT         NOT NULL,
    `max_uses`    INT         NULL COMMENT 'NULL = no limit',
    `used_count`  INT         NOT NULL DEFAULT 0,
    `valid_from`  DATETIME    NULL,
    `valid_to`    DATETIME    NULL,
    `active`      BOOLEAN     NOT NULL DEFAULT 1,
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),

    CONSTRAINT `chk_percent_off` CHECK (`percent_off` BETWEEN 1 AND 99)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = 'Discount codes';

SET @has_discount_code := (SELECT COUNT(*)
                           FROM information_schema.columns
                           WHERE table_schema = 'tickethub'
                             AND table_name = 'tbl_payment_transaction'
                             AND column_name = 'discount_code');
SET @add_discount_code := IF(@has_discount_code = 0,
                             'ALTER TABLE `tickethub`.`tbl_payment_transaction` ADD COLUMN `discount_code` VARCHAR(32) NULL COMMENT ''Discount taken off amount'' AFTER `amount`',
                             'SELECT 1');
PREPARE add_discount_code FROM @add_discount_code;
EXECUTE add_discount_code;
DEALLOCATE PREPARE add_discount_code;

INSERT IGNORE INTO `tickethub`.`tbl_discount_code` (`id`, `code`, `percent_off`, `active`)
VALUES (UUID(), 'WELCOME20', 20, 1);

SET @excerpt :=
        'Lorem ipsum dolor sit amet consectetur. A vivamus donec bibendum massa erat the ultrices nulla. Velit euismod gravida...';
SET @lorem1 :=
        'Lorem ipsum dolor sit amet consectetur. Id ullamcorper vitae sed eu donec neque tristique risus scelerisque. Integer nunc interdum a in nisi pulvinar et varius pellentesque. Pharetra hendrerit massa commodo nisi. Pellentesque dictum malesuada cras justo lacus semper ac. Fringilla orci ornare scelerisque arcu lorem mauris. Feugiat dapibus varius sed facilisis mauris mattis risus natoque.';
SET @lorem2 :=
        'Enim purus sit tortor donec eget orci accumsan. Eu euismod nam mattis lobortis dolor neque. Sit ut vel suspendisse feugiat pharetra nullam pulvinar tellus amet. Pharetra consequat neque nunc magna magna nisl. Eget nisl sapien in volutpat. Diam erat elementum id lectus dignissim.';

INSERT IGNORE INTO `tickethub`.`tbl_post`
(`id`, `slug`, `title`, `excerpt`, `cover_url`, `author_name`, `author_avatar`, `read_minutes`, `view_count`,
 `published_at`, `status`)
VALUES ('00000000-0000-7000-8000-000000000101', 'taylor-swift-reputation-stadium', 'Taylor Swift Reputation Stadium',
        @excerpt, '/images/pages/blog/post-1.jpg', 'Jonathan Wills', '/images/pages/blog/author-1.jpg', 8, 40,
        '2024-07-12 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000102', '3x-band-falling-apart', '3X Band Are Falling Apart!', @excerpt,
        '/images/pages/blog/post-2.jpg', 'Mick Smith', '/images/pages/blog/author-2.jpg', 12, 35, '2024-07-17 09:00:00',
        1),
       ('00000000-0000-7000-8000-000000000103', 'yanni-concert-england', 'Yanni Big Concert in England', @excerpt,
        '/images/pages/blog/post-3.jpg', 'Rayan Gosling', '/images/pages/blog/author-3.jpg', 6, 30,
        '2024-06-18 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000105', 'new-band-spain', 'New Band Was Born in Spain', @excerpt,
        '/images/pages/blog/post-5.jpg', 'Loocie Hearts', '/images/pages/blog/author-5.jpg', 8, 25,
        '2024-05-10 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000106', 'turkey-summer-festivals', 'Turkey''s Festivals in Summer', @excerpt,
        '/images/pages/blog/post-6.jpg', 'Nancy Sunser', '/images/pages/blog/author-6.jpg', 4, 100,
        '2024-07-01 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000107', '3x-band-tour-split', '3X Band Are Falling Apart!', @excerpt,
        '/images/pages/blog/post-7.jpg', 'Magiee Goodman', '/images/pages/blog/author-7.jpg', 6, 20,
        '2024-07-17 08:00:00', 1),
       ('00000000-0000-7000-8000-000000000108', 'royal-albert-hall-concerts', 'Royal Albert Hall New Concerts',
        @excerpt, '/images/pages/blog/post-8.jpg', 'Niko Niga', '/images/pages/blog/author-8.jpg', 3, 400,
        '2024-07-17 07:00:00', 1),
       ('00000000-0000-7000-8000-000000000109', 'summer-music-festivals', 'Summer Music Festivals', @excerpt,
        '/images/pages/blog/post-9.jpg', 'Amir Sakhif', '/images/pages/blog/author-9.jpg', 7, 300,
        '2024-06-03 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000110', 'concert-hall-manager', 'Concert Hall Manager will Change', @excerpt,
        '/images/pages/blog/post-10.jpg', 'Marian Ed', '/images/pages/blog/author-10.jpg', 10, 15,
        '2024-06-13 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000111', 'taylor-swift-new-tour', 'Taylor Swift Band will be in New Tour',
        @excerpt, '/images/pages/blog/post-11.jpg', 'Jonathan Wills', '/images/pages/blog/author-11.jpg', 5, 10,
        '2024-07-07 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000112', 'adele-manager', 'Adele Manager Has Changed', @excerpt,
        '/images/pages/blog/post-12.jpg', 'Justin Nine', '/images/pages/blog/author-12.jpg', 10, 5,
        '2024-07-17 06:00:00', 1),
       ('00000000-0000-7000-8000-000000000113', '3x-band-stage', '3X Band Are Falling Apart!', @excerpt,
        '/images/pages/blog/popular-1.jpg', 'Jonathan Wills', '/images/pages/blog/author-1.jpg', 9, 500,
        '2024-07-17 05:00:00', 1),
       ('00000000-0000-7000-8000-000000000114', 'germany-festivals', 'Germany''s Festivals On Fire', @excerpt,
        '/images/pages/blog/popular-2.jpg', 'Jonathan Wills', '/images/pages/blog/author-1.jpg', 8, 200,
        '2024-07-04 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000201', 'taylor-world-tour', 'Taylor Swift in Biggest World Tour', @excerpt,
        '/images/landing/news/news-1.jpg', 'Jonathan Wills', '/images/landing/news/author-1.jpg', 5, 0,
        '2024-07-17 04:00:00', 1),
       ('00000000-0000-7000-8000-000000000202', 'royal-albert-hall', 'Royal Albert Hall New Events', @excerpt,
        '/images/landing/news/news-2.jpg', 'Marian Ed', '/images/landing/news/author-2.jpg', 10, 0,
        '2024-06-13 08:00:00', 1),
       ('00000000-0000-7000-8000-000000000203', 'yanni-london', 'Yanni Will Be in London', @excerpt,
        '/images/landing/news/news-3.jpg', 'Jack Nikelson', '/images/landing/news/author-3.jpg', 7, 0,
        '2024-05-08 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000204', 'classic-piano-night', 'Classic Piano Night Returns', @excerpt,
        '/images/landing/news/news-3.jpg', 'Jack Nikelson', '/images/landing/news/author-3.jpg', 4, 0,
        '2024-04-22 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000205', 'stadium-tour', 'Behind the Scenes of a Stadium Tour', @excerpt,
        '/images/landing/news/news-1.jpg', 'Jonathan Wills', '/images/landing/news/author-1.jpg', 6, 0,
        '2024-04-02 09:00:00', 1),
       ('00000000-0000-7000-8000-000000000206', 'summer-at-the-hall', 'Summer Concerts at the Royal Albert Hall',
        @excerpt, '/images/landing/news/news-2.jpg', 'Marian Ed', '/images/landing/news/author-2.jpg', 8, 0,
        '2024-03-15 09:00:00', 1);

-- the one post with a full article
INSERT IGNORE INTO `tickethub`.`tbl_post`
(`id`, `slug`, `title`, `subtitle`, `excerpt`, `cover_url`, `author_name`, `author_avatar`, `read_minutes`, `sections`,
 `view_count`, `published_at`, `status`)
VALUES ('00000000-0000-7000-8000-000000000104', 'new-festivals-coming', 'New Festivals are Coming',
        'Here are the Unmissable European music festival of 2024', @excerpt, '/images/pages/blog/festival-hero.jpg',
        'Nick Webster', '/images/pages/blog/author-4.jpg', 5,
        JSON_ARRAY(
                JSON_OBJECT('id', 'introduction', 'toc', 'Introduction', 'title', 'Introduction', 'date', NULL, 'image',
                            NULL,
                            'paragraphs', JSON_ARRAY(@lorem1, @lorem2)),
                JSON_OBJECT('id', 'uk', 'toc', 'UK - (15-18 May 2024)', 'title', 'UK - The Great Escape', 'date',
                            '15 - 18 May 2024',
                            'image', '/images/pages/blog/festival-uk.jpg', 'paragraphs', JSON_ARRAY(@lorem1, @lorem2)),
                JSON_OBJECT('id', 'netherland', 'toc', 'Netherland - (7-9 June 2024)', 'title',
                            'Netherland - Best Kept Secret',
                            'date', '7 - 9 June 2024', 'image', '/images/pages/blog/festival-netherland.jpg',
                            'paragraphs', JSON_ARRAY(@lorem1, @lorem2)),
                JSON_OBJECT('id', 'belgium', 'toc', 'Belgium - (4-7 July 2024)', 'title', 'Belgium - Rock Werchter',
                            'date', '4 - 7 July 2024',
                            'image', '/images/pages/blog/festival-belgium.jpg', 'paragraphs', JSON_ARRAY(@lorem1)),
                JSON_OBJECT('id', 'portugal', 'toc', 'Portugal - (11 - 13 July 2024)', 'title', 'Portugal - NOS Alive',
                            'date', '11 - 13 July 2024', 'image', NULL, 'paragraphs', JSON_ARRAY(@lorem2))),
        50, '2024-07-21 09:00:00', 1);

INSERT IGNORE INTO `tickethub`.`tbl_review` (`id`, `name`, `email`, `rating`, `comment`, `status`, `created_at`)
VALUES ('00000000-0000-7000-8000-000000000301', 'Olivia', 'olivia@example.com', 4,
        'The music was great, we would go anytime again. We had a great time, and the price was fair. Just the location wasn''t easy to find.',
        1, '2024-07-02 09:00:00'),
       ('00000000-0000-7000-8000-000000000302', 'Emily', 'emily@example.com', 5,
        'We got tickets for Taylor Swift when noone else could. We had the best time ever at the concert. Thanks Ticketer, your reselling site made it possible to have what seemed impossible!',
        1, '2024-07-10 09:00:00'),
       ('00000000-0000-7000-8000-000000000303', 'William', 'william@example.com', 5,
        'Ok so credit where its due having raised the issue they quickly got back to me and refunded the difference. They also managed to get me the tickets so my daughter got to see Taylor Swift',
        1, '2024-06-22 09:00:00'),
       ('00000000-0000-7000-8000-000000000304', 'Daisy', 'daisy@example.com', 5,
        'I had such a great experience!!! I bought an eras tour ticket and they promised to transfer it until the upcoming concert which is 10 days away. I got the ticket the day after',
        1, '2024-07-31 09:00:00'),
       ('00000000-0000-7000-8000-000000000305', 'Chloe', 'chloe@example.com', 5,
        'The music was a great time, the location was easy to find and the price was very great. We will be back next year.',
        1, '2024-07-15 09:00:00'),
       ('00000000-0000-7000-8000-000000000306', 'Mathias', 'mathias@example.com', 4,
        'The show was great, anytime again. We had fun. Just the price was too much, and the location wasn''t very close. A great time.',
        1, '2024-07-28 09:00:00'),
       ('00000000-0000-7000-8000-000000000307', 'Sophie', 'sophie@example.com', 5,
        'The customer rep was really friendly and helped me resolve the issue of mobile transfer tickets. He even gave me a call back once.',
        1, '2024-08-01 10:00:00'),
       ('00000000-0000-7000-8000-000000000308', 'James', 'james@example.com', 5,
        'Thank you Ticketer. It explained clearly what I needed to do to ensure the process went smoothly and responded quickly to the issues I needed help with.',
        1, '2024-08-01 09:00:00'),
       ('00000000-0000-7000-8000-000000000309', 'Eliza', 'eliza@example.com', 5,
        'Called couple of days ago. Agent Maria was extremely helpful and extremely kind. They have good employees. Xoxo',
        1, '2024-08-23 09:00:00');
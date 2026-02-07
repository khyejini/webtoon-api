package org.webtoon.domain.user;

import jakarta.persistence.*;
import lombok.Getter;
import org.webtoon.domain.common.BaseTimeEntity;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(
        name="USER"
        , uniqueConstraints = {
                    @UniqueConstraint(name = "UK_USER", columnNames = {"login_id"})
          }
)
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "USER_ID")
    private Long userID;

    @Column(name = "LOGIN_ID", nullable = false, updatable = false, length = 15)
    private String loginId;

    @Column(name = "USER_NAME", nullable = false, length = 50)
    private String userName;

    @Column(name = "STATUS", nullable = false, length = 1, columnDefinition = "CHAR")
    private String status;

    @Column(name = "EXP_DTTM")
    private LocalDateTime modDttm;
}

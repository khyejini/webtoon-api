package org.webtoon.repository.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.webtoon.domain.user.User;

public interface UserRepository extends JpaRepository<User, Long> {
}

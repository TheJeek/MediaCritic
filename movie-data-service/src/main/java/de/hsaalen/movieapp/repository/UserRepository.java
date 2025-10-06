/**
 * UserRepository.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * The interface User repository.
 */
public interface UserRepository extends JpaRepository<Users, Long> {
    /**
     * Find by username optional.
     *
     * @param username the username
     * @return the optional
     */
    Optional<Users> findByUsername(String username);
}


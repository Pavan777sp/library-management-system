package com.library.repository;
import com.library.entity.LibraryMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LibraryMemberRepository extends JpaRepository<LibraryMember, Long> {
    Optional<LibraryMember> findByEmailIgnoreCase(String email);
    List<LibraryMember> findByActiveTrue();
    boolean existsByEmailIgnoreCase(String email);
}

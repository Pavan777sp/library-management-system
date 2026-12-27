package com.library.service;

import com.library.dto.ApiDtos.*;
import com.library.entity.LibraryMember;
import com.library.exception.*;
import com.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService {
    private final LibraryMemberRepository members;
    private final AccountRepository accounts;
    private final IssueRecordRepository issues;
    public UserService(LibraryMemberRepository members, AccountRepository accounts, IssueRecordRepository issues) {
        this.members = members; this.accounts = accounts; this.issues = issues;
    }
    @Transactional(readOnly = true)
    public List<MemberResponse> list() { return members.findByActiveTrue().stream().map(this::map).toList(); }
    @Transactional(readOnly = true)
    public MemberResponse get(Long id) { return map(find(id)); }
    @Transactional
    public MemberResponse create(MemberRequest r) {
        if (members.existsByEmailIgnoreCase(r.email())) throw new ConflictException("A member with this email already exists.");
        return map(members.save(new LibraryMember(r.name().trim(), r.email().trim().toLowerCase(), r.contact())));
    }
    @Transactional
    public MemberResponse update(Long id, MemberRequest r) {
        LibraryMember m = find(id);
        members.findByEmailIgnoreCase(r.email()).filter(other -> !other.getId().equals(id))
            .ifPresent(other -> { throw new ConflictException("Email is already used by another member."); });
        m.update(r.name().trim(), r.email().trim().toLowerCase(), r.contact());
        return map(m);
    }
    @Transactional
    public void deactivate(Long id) {
        LibraryMember m = find(id);
        if (!issues.findByUserIdAndReturnDateIsNull(id).isEmpty())
            throw new ConflictException("Cannot deactivate a member with active book issues.");
        m.deactivate();
        accounts.findByEmailIgnoreCase(m.getEmail()).ifPresent(a -> a.disable());
    }
    private LibraryMember find(Long id) { return members.findById(id).filter(LibraryMember::isActive).orElseThrow(() -> new NotFoundException("Member not found: " + id)); }
    private MemberResponse map(LibraryMember m) { return new MemberResponse(m.getId(), m.getName(), m.getEmail(), m.getContact(), m.isActive()); }
}

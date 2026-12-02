package com.gym.service;

import com.gym.exception.EntityNotFoundException;
import com.gym.model.Membership;
import com.gym.model.MembershipFactory;
import com.gym.repository.Repository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MembershipService {
    private final Repository<Membership> membershipRepo;

    public MembershipService(Repository<Membership> membershipRepo) {
        this.membershipRepo = membershipRepo;
    }

    public Membership registerMembership(String type, String memberName, double basePrice,
                                         int durationMonths, int extraCount,
                                         String trainerId, boolean spaAccess) {
        if (durationMonths <= 0) {
            throw new IllegalArgumentException("Duration must be at least 1 month.");
        }
        String id = generateId();
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(durationMonths);
        Membership membership = MembershipFactory.create(
                type, id, memberName, basePrice, start, end, true, extraCount, trainerId, spaAccess);
        membershipRepo.save(membership);
        return membership;
    }

    public Membership getById(String id) throws EntityNotFoundException {
        return membershipRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Membership not found: " + id));
    }

    public List<Membership> getAllSortedByEndDate() {
        List<Membership> list = membershipRepo.findAll();
        Collections.sort(list);
        return list;
    }

    public List<Membership> getAllSortedByName() {
        List<Membership> list = membershipRepo.findAll();
        list.sort(Comparator.comparing(Membership::getMemberName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public void renewMembership(String id, int extraMonths) throws EntityNotFoundException {
        Membership membership = getById(id);
        membership.renew(extraMonths);
        membershipRepo.save(membership);
    }

    public void deactivateMembership(String id) throws EntityNotFoundException {
        Membership membership = getById(id);
        membership.setActive(false);
        membershipRepo.save(membership);
    }

    private String generateId() {
        int next = membershipRepo.findAll().size() + 1;
        String candidate = String.format("M-%03d", next);
        while (membershipRepo.existsById(candidate)) {
            next++;
            candidate = String.format("M-%03d", next);
        }
        return candidate;
    }
}

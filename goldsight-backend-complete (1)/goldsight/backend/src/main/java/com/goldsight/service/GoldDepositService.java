package com.goldsight.service;

import com.goldsight.dto.request.GoldDepositRequest;
import com.goldsight.dto.response.GoldDepositResponse;
import com.goldsight.exception.ResourceNotFoundException;
import com.goldsight.model.GoldDeposit;
import com.goldsight.model.User;
import com.goldsight.model.User.Role;
import com.goldsight.repository.GoldDepositRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GoldDepositService {

    private final GoldDepositRepository depositRepository;

    // ─── Create ───────────────────────────────────────────────────────────────

    public GoldDepositResponse create(GoldDepositRequest req, User owner) {
        GoldDeposit deposit = GoldDeposit.builder()
                .siteName(req.getSiteName())
                .region(req.getRegion())
                .latitude(req.getLatitude())
                .longitude(req.getLongitude())
                .soilPh(req.getSoilPh())
                .ironContent(req.getIronContent())
                .silicaContent(req.getSilicaContent())
                .sulphideContent(req.getSulphideContent())
                .depthMeters(req.getDepthMeters())
                .rockType(req.getRockType())
                .previousYieldGramsPerTon(req.getPreviousYieldGramsPerTon())
                .areaHectares(req.getAreaHectares())
                .status(req.getStatus() != null ? req.getStatus() : GoldDeposit.DepositStatus.ACTIVE)
                .owner(owner)
                .build();

        GoldDeposit saved = depositRepository.save(deposit);
        log.info("Deposit created: '{}' by {}", saved.getSiteName(), owner.getEmail());
        return GoldDepositResponse.from(saved);
    }

    // ─── Read ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @Cacheable(value = "deposits", key = "#id")
    public GoldDepositResponse getById(UUID id) {
        return depositRepository.findById(id)
                .map(GoldDepositResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Deposit not found: " + id));
    }

    @Transactional(readOnly = true)
    public Page<GoldDepositResponse> getAll(Pageable pageable) {
        return depositRepository.findAll(pageable).map(GoldDepositResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<GoldDepositResponse> getByOwner(UUID ownerId, Pageable pageable) {
        return depositRepository.findByOwnerId(ownerId, pageable).map(GoldDepositResponse::from);
    }

    @Transactional(readOnly = true)
    public List<GoldDepositResponse> getByRegion(String region) {
        return depositRepository.findByRegionOrderBySiteNameAsc(region)
                .stream().map(GoldDepositResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<GoldDepositResponse> findNearby(double lat, double lon, double radiusKm) {
        return depositRepository.findWithinRadius(lat, lon, radiusKm * 1000.0)
                .stream().map(GoldDepositResponse::from).toList();
    }

    // ─── Update ───────────────────────────────────────────────────────────────

    @CacheEvict(value = "deposits", key = "#id")
    public GoldDepositResponse update(UUID id, GoldDepositRequest req, User currentUser) {
        GoldDeposit deposit = depositRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deposit not found: " + id));

        requireOwnerOrAdmin(deposit, currentUser);

        deposit.setSiteName(req.getSiteName());
        deposit.setRegion(req.getRegion());
        deposit.setLatitude(req.getLatitude());
        deposit.setLongitude(req.getLongitude());
        deposit.setSoilPh(req.getSoilPh());
        deposit.setIronContent(req.getIronContent());
        deposit.setSilicaContent(req.getSilicaContent());
        deposit.setSulphideContent(req.getSulphideContent());
        deposit.setDepthMeters(req.getDepthMeters());
        deposit.setRockType(req.getRockType());
        deposit.setPreviousYieldGramsPerTon(req.getPreviousYieldGramsPerTon());
        deposit.setAreaHectares(req.getAreaHectares());
        if (req.getStatus() != null) deposit.setStatus(req.getStatus());

        log.info("Deposit updated: '{}' by {}", deposit.getSiteName(), currentUser.getEmail());
        return GoldDepositResponse.from(depositRepository.save(deposit));
    }

    // ─── Delete ───────────────────────────────────────────────────────────────

    @CacheEvict(value = "deposits", key = "#id")
    public void delete(UUID id, User currentUser) {
        GoldDeposit deposit = depositRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deposit not found: " + id));

        requireOwnerOrAdmin(deposit, currentUser);
        depositRepository.delete(deposit);
        log.info("Deposit deleted: '{}' by {}", deposit.getSiteName(), currentUser.getEmail());
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    private void requireOwnerOrAdmin(GoldDeposit deposit, User user) {
        boolean isAdmin = user.getRoles().contains(Role.ADMIN);
        boolean isOwner = deposit.getOwner() != null
                && deposit.getOwner().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You do not own this deposit");
        }
    }
}

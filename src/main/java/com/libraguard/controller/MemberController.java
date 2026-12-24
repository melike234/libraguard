package com.libraguard.controller;

import com.libraguard.dto.MemberRequest;
import com.libraguard.dto.MemberResponse;
import com.libraguard.dto.MemberStatusRequest;
import com.libraguard.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@Tag(name = "Members", description = "Kutuphane uye yonetim islemleri")
public class MemberController {

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Uyeleri listele, ara veya aktiflik durumuna gore filtrele")
    public List<MemberResponse> list(
            @RequestParam(name = "query", required = false) String query,
            @RequestParam(name = "active", required = false) Boolean active
    ) {
        return service.listMembers(query, active);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Tek bir uyeyi getir")
    public MemberResponse getOne(@PathVariable Long id) {
        return service.getMemberById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Yeni uye kaydet")
    public MemberResponse add(@Valid @RequestBody MemberRequest payload) {
        return service.createMember(payload);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Uye bilgilerini guncelle")
    public MemberResponse edit(@PathVariable Long id, @Valid @RequestBody MemberRequest payload) {
        return service.updateMember(id, payload);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Uyenin aktif/pasif durumunu guncelle")
    public MemberResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody MemberStatusRequest payload
    ) {
        return service.updateMemberStatus(id, payload.active());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Uye kaydini sil")
    public void remove(@PathVariable Long id) {
        service.deleteMember(id);
    }
}

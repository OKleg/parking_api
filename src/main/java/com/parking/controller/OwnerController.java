package com.parking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.model.Owner;
import com.parking.repository.OwnerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.io.BufferedReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.web.bind.annotation.RequestBody;
@RestController
@RequestMapping("/owners")
@Tag(name = "Owners")
@CrossOrigin(origins = "*")
public class OwnerController {

    private final OwnerRepository ownerRepository;

    public OwnerController(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    // GET /api/owners
    @Operation(summary = "Получить всех владельцев")
    @GetMapping
    public ResponseEntity<List<Owner>> getAllOwners() {
        List<Owner> owners = ownerRepository.findAll();
        return ResponseEntity.ok(owners);
    }

    // GET /api/owners/search?query=...
    @Operation(summary = "Поиск по ФИО")
    @GetMapping("/search")
    public ResponseEntity<List<Owner>> searchOwners(@RequestParam String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(ownerRepository.findAll());
        }
        List<Owner> owners = ownerRepository.findByFullNameContaining(query.trim());
        return ResponseEntity.ok(owners);
    }

    // GET /api/owners/{id}
    @Operation(summary = "Получить владельца по ID")
    @GetMapping("/{id}")
    public ResponseEntity<Owner> getOwnerById(@PathVariable Integer id) {
        return ownerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // POST /api/owners
    @Operation(summary = "Создать нового владельца")
    @PostMapping
     public ResponseEntity<?> createOwner(@RequestBody Owner owner) {//@RequestParam Map<String, String> request
        try {
            if (owner.getFullName() == null || owner.getFullName().trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Owner newOwner = new Owner(owner.getFullName().trim());
            Owner savedOwner = ownerRepository.save(newOwner);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedOwner);

        } catch (Exception e) {
            System.out.println("Exception in createOwner: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Exception: " + e.getMessage());
        }
       /* try {
            System.out.println("Request map: " + request);

            if (request == null || !request.containsKey("fullName")) {
                return ResponseEntity.badRequest().build();
            }

            String fullName = request.get("fullName");
            if (fullName == null || fullName.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            Owner owner = new Owner(fullName.trim());
            Owner savedOwner = ownerRepository.save(owner);

            return ResponseEntity.status(HttpStatus.CREATED).body(savedOwner);

        } catch (Exception e) {
            System.out.println("Error parsing JSON: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Invalid JSON: " + e.getMessage());
        }*/
    }

    // PUT /api/owners/{id} - обновить владельца
    @Operation(summary = "Обновить владельца")
    @PutMapping("/{id}")
    public ResponseEntity<Owner> updateOwner(@PathVariable Integer id, @RequestBody Owner owner) {
        if (!ownerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        if (owner.getFullName() == null || owner.getFullName().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        owner.setId(id);
        Owner updatedOwner = ownerRepository.update(owner);
        return ResponseEntity.ok(updatedOwner);
    }
    // DELETE /api/owners/{id} - удалить владельца
    @Operation(summary = "Удалить владельца")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOwner(@PathVariable Integer id) {
        if (!ownerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        boolean deleted = ownerRepository.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

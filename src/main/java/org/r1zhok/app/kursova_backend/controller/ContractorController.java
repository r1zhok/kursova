package org.r1zhok.app.kursova_backend.controller;

import org.r1zhok.app.kursova_backend.dto.ContractorRequestDTO;
import org.r1zhok.app.kursova_backend.entity.Contractor;
import org.r1zhok.app.kursova_backend.repository.ContractorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/contractors")
@CrossOrigin(origins = "*")
public class ContractorController {

    @Autowired
    private ContractorRepository contractorRepository;

    @GetMapping
    public ResponseEntity<List<Contractor>> getAllContractors() {
        List<Contractor> contractors = contractorRepository.findAll();
        return ResponseEntity.ok(contractors);
    }

    @PostMapping
    public ResponseEntity<Contractor> createContractor(@RequestBody ContractorRequestDTO dto) {
        Contractor contractor = new Contractor();
        contractor.setName(dto.getName());
        contractor.setPhone(dto.getPhone());
        contractor.setEmail(dto.getEmail());
        contractor.setAddress(dto.getAddress());

        Contractor savedContractor = contractorRepository.save(contractor);
        return new ResponseEntity<>(savedContractor, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contractor> updateContractor(@PathVariable Long id, @RequestBody ContractorRequestDTO dto) {
        Contractor existingContractor = contractorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Контрагента з ID " + id + " не знайдено"));

        existingContractor.setName(dto.getName());
        existingContractor.setPhone(dto.getPhone());
        existingContractor.setEmail(dto.getEmail());
        existingContractor.setAddress(dto.getAddress());

        Contractor updatedContractor = contractorRepository.save(existingContractor);
        return ResponseEntity.ok(updatedContractor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContractor(@PathVariable Long id) {
        if (!contractorRepository.existsById(id)) {
            throw new RuntimeException("Контрагента з ID " + id + " не знайдено");
        }
        contractorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
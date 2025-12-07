package org.r1zhok.app.kursova_backend.controller;

import org.r1zhok.app.kursova_backend.dto.MovementDTO;
import org.r1zhok.app.kursova_backend.dto.MovementResponseDTO;
import org.r1zhok.app.kursova_backend.entity.Arrival;
import org.r1zhok.app.kursova_backend.entity.ProductMovement;
import org.r1zhok.app.kursova_backend.entity.Shipment;
import org.r1zhok.app.kursova_backend.entity.WriteOff;
import org.r1zhok.app.kursova_backend.repository.ProductMovementRepository;
import org.r1zhok.app.kursova_backend.repository.ProductRepository;
import org.r1zhok.app.kursova_backend.service.MovementFactory;
import org.r1zhok.app.kursova_backend.service.StockSubject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/movements")
@CrossOrigin(origins = "*")
public class MovementController {

    @Autowired
    private MovementFactory movementFactory;

    @Autowired
    private ProductMovementRepository movementRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockSubject stockSubject;

    @PostMapping("/arrival")
    public ResponseEntity<MovementResponseDTO> createArrival(@RequestBody MovementDTO dto) {
        var product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Товар не знайдено"));

        int oldQuantity = product.getQuantity();

        Arrival arrival = movementFactory.createArrival(
                dto.getProductId(),
                dto.getQuantity(),
                dto.getUserId(),
                dto.getDescription()
        );

        arrival.execute();
        Arrival saved = movementRepository.save(arrival);
        productRepository.save(product);

        stockSubject.notifyObservers(product, oldQuantity, product.getQuantity());
        MovementResponseDTO responseDto = MovementResponseDTO.from(saved, product.getName());

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PostMapping("/shipment")
    public ResponseEntity<MovementResponseDTO> createShipment(@RequestBody MovementDTO dto) {
        var product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Товар не знайдено"));

        int oldQuantity = product.getQuantity();

        Shipment shipment = movementFactory.createShipment(
                dto.getProductId(),
                dto.getQuantity(),
                dto.getUserId(),
                dto.getDescription()
        );

        shipment.execute();
        Shipment saved = movementRepository.save(shipment);
        productRepository.save(product);

        stockSubject.notifyObservers(product, oldQuantity, product.getQuantity());
        MovementResponseDTO responseDto = MovementResponseDTO.from(saved, product.getName());

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PostMapping("/writeoff")
    public ResponseEntity<MovementResponseDTO> createWriteOff(@RequestBody MovementDTO dto) {
        var product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Товар не знайдено"));

        int oldQuantity = product.getQuantity();

        WriteOff writeOff = movementFactory.createWriteOff(
                dto.getProductId(),
                dto.getQuantity(),
                dto.getUserId(),
                dto.getReason()
        );

        writeOff.execute();
        WriteOff saved = movementRepository.save(writeOff);
        productRepository.save(product);

        stockSubject.notifyObservers(product, oldQuantity, product.getQuantity());
        MovementResponseDTO responseDto = MovementResponseDTO.from(saved, product.getName());

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<MovementResponseDTO>> getMovementsByProduct(@PathVariable Long productId) {
        List<ProductMovement> movements = movementRepository.findByProduct_Id(productId);
        List<MovementResponseDTO> dtos = movements.stream()
                .map(movement -> {
                    String productName = movement.getProduct() != null ? movement.getProduct().getName() : "N/A";
                    return MovementResponseDTO.from(movement, productName);
                })
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping
    public ResponseEntity<List<MovementResponseDTO>> getMovementsByDateRange(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        LocalDateTime actualStart = (start != null)
                ? start
                : LocalDateTime.of(1970, 1, 1, 0, 0, 0);
        LocalDateTime actualEnd = (end != null)
                ? end
                : LocalDateTime.now();
        List<ProductMovement> movements = movementRepository.findByDateBetween(actualStart, actualEnd);
        List<MovementResponseDTO> dtos = movements.stream()
                .map(movement -> {
                    String productName = movement.getProduct() != null ? movement.getProduct().getName() : "N/A";
                    return MovementResponseDTO.from(movement, productName);
                })
                .toList();

        return ResponseEntity.ok(dtos);
    }
}

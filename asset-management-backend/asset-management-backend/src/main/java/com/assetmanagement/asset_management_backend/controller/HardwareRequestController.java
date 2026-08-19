package com.assetmanagement.asset_management_backend.controller;

import com.assetmanagement.asset_management_backend.entity.AssetRequest;
import com.assetmanagement.asset_management_backend.service.HardwareRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hardware-requests")
@CrossOrigin(origins = "http://localhost:4200")
public class HardwareRequestController {

    private final HardwareRequestService service;

    public HardwareRequestController(HardwareRequestService service) {
        this.service = service;
    }

    // ==========================
    // CREATE REQUEST
    // ==========================
    @PostMapping
    public AssetRequest createRequest(@RequestBody AssetRequest request) {

        System.out.println("Creating Request : " + request);

        AssetRequest savedRequest = service.saveRequest(request);

        System.out.println("Saved Request ID : " + savedRequest.getRequestId());

        return savedRequest;
    }

    // ==========================
    // GET ALL REQUESTS
    // ==========================
    @GetMapping
    public List<AssetRequest> getAllRequests() {

        List<AssetRequest> requests = service.getAllRequests();

        System.out.println("Total Requests : " + requests.size());

        return requests;
    }

    // ==========================
    // GET REQUEST BY ID
    // ==========================
    @GetMapping("/{id}")
    public ResponseEntity<AssetRequest> getRequestById(@PathVariable Integer id) {

        System.out.println("Received Request ID : " + id);

        return service.getRequestById(id)
                .map(request -> {

                    System.out.println("Request Found : " + request);

                    return ResponseEntity.ok(request);

                })
                .orElseGet(() -> {

                    System.out.println("Request NOT Found for ID : " + id);

                    return ResponseEntity.notFound().build();

                });
    }

    // ==========================
    // DELETE REQUEST
    // ==========================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Integer id) {

        System.out.println("Deleting Request ID : " + id);

        service.deleteRequest(id);

        return ResponseEntity.noContent().build();
    }

    // ==========================
    // GET BY REQUEST NUMBER
    // ==========================
    @GetMapping("/request-no/{requestNo}")
    public ResponseEntity<AssetRequest> getByRequestNo(@PathVariable String requestNo) {

        System.out.println("Searching Request No : " + requestNo);

        return service.getRequestByRequestNo(requestNo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ==========================
    // GET BY REQUEST STATUS
    // ==========================
    @GetMapping("/status/{status}")
    public List<AssetRequest> getByStatus(@PathVariable String status) {

        System.out.println("Searching Status : " + status);

        return service.getRequestsByStatus(status);
    }

    // ==========================
    // GET BY ASSET STATUS
    // ==========================
    @GetMapping("/asset-status/{assetStatus}")
    public List<AssetRequest> getByAssetStatus(@PathVariable String assetStatus) {

        System.out.println("Searching Asset Status : " + assetStatus);

        return service.getRequestsByAssetStatus(assetStatus);
    }

    // ==========================
    // GET BY SUBMITTED BY
    // ==========================
    @GetMapping("/submitted-by/{submittedBy}")
    public List<AssetRequest> getBySubmittedBy(@PathVariable String submittedBy) {

        System.out.println("Searching Submitted By : " + submittedBy);

        return service.getRequestsBySubmittedBy(submittedBy);
    }

    // ==========================
    // APPROVE REQUEST
    // ==========================
    @PutMapping("/{id}/approve")
    public ResponseEntity<AssetRequest> approveRequest(@PathVariable Integer id) {

        System.out.println("Approving Request ID : " + id);

        AssetRequest request = service.approveRequest(id);

        System.out.println("Approved Successfully.");

        return ResponseEntity.ok(request);
    }

    // ==========================
    // CANCEL REQUEST
    // ==========================
    @PutMapping("/{id}/cancel")
    public ResponseEntity<AssetRequest> cancelRequest(@PathVariable Integer id) {

        System.out.println("Cancelling Request ID : " + id);

        AssetRequest request = service.cancelRequest(id);

        System.out.println("Cancelled Successfully.");

        return ResponseEntity.ok(request);
    }
}
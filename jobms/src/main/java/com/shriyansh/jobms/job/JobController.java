package com.shriyansh.jobms.job;

import com.shriyansh.jobms.job.dto.JobDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }
    @GetMapping
    public ResponseEntity<List<JobDTO>> findAll() {
        return ResponseEntity.ok(jobService.findAll());
    }

    @PostMapping
    public ResponseEntity<String> createJob(@RequestBody Job job) {
        jobService.createJob(job);
        return ResponseEntity.status(201).body("Job added successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDTO> getJobById(@PathVariable Long id) {
        JobDTO jobDTO = jobService.getJobById(id);
        if(jobDTO != null){
            return ResponseEntity.ok(jobDTO);
        }
        return ResponseEntity.status(404).body(null);
    }

    @DeleteMapping("/{id}")
    public  ResponseEntity<String> DeleteJob(@PathVariable Long id) {
        Boolean isDeleted = jobService.deleteJobById(id);
        if(isDeleted){
            return ResponseEntity.status(200).body("Job deleted successfully");
        }
        return ResponseEntity.status(404).body(null);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateJob(@PathVariable Long id, @RequestBody Job updatedJob) {
        Boolean isUpdated = jobService.updateJob(id, updatedJob);
        if(isUpdated){
            return ResponseEntity.status(200).body("Job updated successfully");
        }
        return ResponseEntity.status(404).body(null);
    }
}

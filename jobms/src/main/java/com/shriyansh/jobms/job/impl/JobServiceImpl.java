package com.shriyansh.jobms.job.impl;

import com.shriyansh.jobms.job.Job;
import com.shriyansh.jobms.job.JobRepository;
import com.shriyansh.jobms.job.JobService;
import com.shriyansh.jobms.job.clients.CompanyClient;
import com.shriyansh.jobms.job.clients.ReviewClient;
import com.shriyansh.jobms.job.dto.JobDTO;
import com.shriyansh.jobms.job.external.Company;
import com.shriyansh.jobms.job.external.Review;
import com.shriyansh.jobms.job.mapper.jobMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class JobServiceImpl implements JobService {

    JobRepository jobRepository;
    private CompanyClient companyClient;
    private ReviewClient reviewClient;

    int retries = 0;
    public JobServiceImpl(
            JobRepository jobRepository,
            CompanyClient companyClient,
            ReviewClient reviewClient) {
        this.jobRepository = jobRepository;
        this.companyClient = companyClient;
        this.reviewClient = reviewClient;
    }

    @Override
//    @CircuitBreaker(name = "companyBreaker", fallbackMethod = "companyBreakerFallback")
//    @Retry(name = "companyBreaker", fallbackMethod = "companyBreakerFallback")
    @RateLimiter(name = "companyBreaker", fallbackMethod = "companyBreakerFallback")
    public List<JobDTO> findAll() {

        List<Job> jobs = jobRepository.findAll();
        System.out.println("Retry : " + ++retries);
//        return jobs.stream().map(this::convertToJobWithCompanyDTO).collect(Collectors.toList());
        return jobs.stream().map(this::convertToJobWithCompanyDTO).toList();

    }

    public List<String> companyBreakerFallback(Exception e) {
        List<String> list= new ArrayList<>();
        list.add("dummy");
        return list;
    }
    private JobDTO convertToJobWithCompanyDTO(Job job) {
        if(job == null) return null;
        Company company = companyClient.getCompany(job.getCompanyId());
        List<Review> reviews = reviewClient.getReviews(job.getCompanyId());
        return jobMapper.mapToJobWithCompanyDTO(job, company, reviews);
    }

    @Override
    public void createJob(Job job) {
//        System.out.println("Before, Job ID: " + job.getId());
        jobRepository.save(job);
//        System.out.println("After, Job ID: " + job.getId());
    }

    @Override
    public JobDTO getJobById(Long id) {
        Job job =  jobRepository.findById(id).orElse(null);
        return convertToJobWithCompanyDTO(job);
    }

    @Override
    public Boolean deleteJobById(Long id) {
        if(jobRepository.existsById(id)) {
            jobRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public Boolean updateJob(Long id, Job updatedJob) {
        Optional<Job> jobOptional = jobRepository.findById(id);
        if(jobOptional.isPresent()){
            Job job = jobOptional.get();
            job.setTitle(updatedJob.getTitle());
            job.setDescription(updatedJob.getDescription());
            job.setMinSalary(updatedJob.getMinSalary());
            job.setMaxSalary(updatedJob.getMaxSalary());
            job.setLocation(updatedJob.getLocation());
            jobRepository.save(job);
            return true;
        }
        return false;
    }
}

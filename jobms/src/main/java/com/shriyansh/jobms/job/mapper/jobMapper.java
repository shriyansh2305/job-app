package com.shriyansh.jobms.job.mapper;

import com.shriyansh.jobms.job.Job;
import com.shriyansh.jobms.job.dto.JobDTO;
import com.shriyansh.jobms.job.external.Company;
import com.shriyansh.jobms.job.external.Review;

import java.util.List;

public class jobMapper {
    public static JobDTO mapToJobWithCompanyDTO(
            Job job,
            Company company,
            List<Review> reviews) {
        JobDTO jobDTO = new JobDTO();
        jobDTO.setId(job.getId());
        jobDTO.setTitle(job.getTitle());
        jobDTO.setDescription(job.getDescription());
        jobDTO.setMaxSalary(job.getMaxSalary());
        jobDTO.setMinSalary(job.getMinSalary());
        jobDTO.setLocation(job.getLocation());
        jobDTO.setCompany(company);
        jobDTO.setReviews(reviews);
        return jobDTO;
    }
}

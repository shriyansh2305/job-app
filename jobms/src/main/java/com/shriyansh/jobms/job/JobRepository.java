package com.shriyansh.jobms.job;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
//    spring data jpa will automatically provide the implementation at runtime
}

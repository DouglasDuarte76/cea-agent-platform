package com.cea.eval.runner;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EvalRunRepository extends MongoRepository<EvalRunResult, String> {
    List<EvalRunResult> findAllByOrderByStartedAtDesc();
}

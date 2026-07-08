package com.cea.eval.cost;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DailyModelUsageRepository extends MongoRepository<DailyModelUsage, String> {
    List<DailyModelUsage> findAllByOrderByDateDesc();
}

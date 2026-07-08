package com.cea.agent.cache;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * Cache de contexto de sessão em Redis: guarda as últimas N falas da conversa
 * já concatenadas em texto, evitando reconstruir o contexto a partir do Mongo
 * a cada turno (que é a fonte de verdade durável) — ganho de latência típico
 * de agentes conversacionais de alto volume.
 */
@Service
public class SessionCacheService {

    private final StringRedisTemplate redisTemplate;
    private final Duration ttl;

    public SessionCacheService(
            StringRedisTemplate redisTemplate,
            @Value("${agent.session.ttl-minutes:30}") long ttlMinutes) {
        this.redisTemplate = redisTemplate;
        this.ttl = Duration.ofMinutes(ttlMinutes);
    }

    public String getContext(String sessionId) {
        String value = redisTemplate.opsForValue().get(key(sessionId));
        return value == null ? "" : value;
    }

    public void appendToContext(String sessionId, String line, int maxTurns) {
        String key = key(sessionId);
        String current = redisTemplate.opsForValue().get(key);
        String updated = current == null ? line : current + "\n" + line;

        List<String> lines = List.of(updated.split("\n"));
        if (lines.size() > maxTurns) {
            updated = String.join("\n", lines.subList(lines.size() - maxTurns, lines.size()));
        }

        redisTemplate.opsForValue().set(key, updated, ttl);
    }

    private String key(String sessionId) {
        return "agent:session:" + sessionId;
    }
}

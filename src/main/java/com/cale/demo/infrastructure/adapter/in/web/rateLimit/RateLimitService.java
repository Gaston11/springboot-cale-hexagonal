package com.cale.demo.infrastructure.adapter.in.web.rateLimit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RateLimitService {

    private static final int MAX_SOLICITUDES = 2;
    private static final long VENTANA_SEGUNDOS = 60;

    private static final DefaultRedisScript<Long> SCRIPT = new DefaultRedisScript<>("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[1])
            end
            return count
            """, Long.class);

    private final StringRedisTemplate redisTemplate;

    public RateLimitService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean permitirSolicitud(String usuario) {

        String clave = "ratelimit:" + usuario;

        Long cantidad = redisTemplate.execute(
                SCRIPT,
                List.of(clave),
                String.valueOf(VENTANA_SEGUNDOS)
        );

        return cantidad != null && cantidad <= MAX_SOLICITUDES;
    }
}

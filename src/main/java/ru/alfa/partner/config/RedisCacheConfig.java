package ru.alfa.partner.config;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import ru.alfa.partner.cards.CardDto;

import java.time.Duration;
import java.util.List;

/**
 * Redis cache configuration with 5-minute TTL and JSON value serialization.
 */
@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheConfiguration cacheConfiguration(ObjectMapper objectMapper) {
        JavaType cardListType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, CardDto.class);
        Jackson2JsonRedisSerializer<List<CardDto>> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, cardListType);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }
}

package com.ccyv1.ccy_ai;

import com.ccyv1.ccy_ai.config.RedisChatMemoryStoreConfig;
import dev.langchain4j.community.store.embedding.redis.spring.RedisEmbeddingStoreAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {RedisEmbeddingStoreAutoConfiguration.class})
@MapperScan("com.ccyv1.ccy_ai.mapper")
public class CcyAiApplication {
	public static void main(String[] args) {
		SpringApplication.run(CcyAiApplication.class, args);
	}

}

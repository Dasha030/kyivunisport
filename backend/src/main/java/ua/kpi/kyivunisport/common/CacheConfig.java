package ua.kpi.kyivunisport.common;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** Кеш Caffeine для публічних турнірних таблиць (NFR-01); параметри в application.yml. */
@Configuration
@EnableCaching
public class CacheConfig {}

package ua.kpi.kyivunisport.standings;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Скидає кеш лише ПІСЛЯ успішного коміту, щоб читачі не закешували застарілі дані. */
@Component
public class StandingsCacheEvictor {
    private final CacheManager cacheManager;

    public StandingsCacheEvictor(CacheManager cacheManager) { this.cacheManager = cacheManager; }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onChanged(StandingsChangedEvent event) {
        Cache cache = cacheManager.getCache(StandingsService.CACHE);
        if (cache != null) {
            cache.evict(event.tournamentId());
        }
    }
}

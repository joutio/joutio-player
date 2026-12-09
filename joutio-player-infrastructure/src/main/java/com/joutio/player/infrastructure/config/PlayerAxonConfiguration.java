package com.joutio.player.infrastructure.config;

import org.axonframework.common.caching.Cache;
import org.axonframework.common.caching.WeakReferenceCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cache d'agrégats Axon de la présence ({@code @Aggregate(cache = "playerPresenceAggregateCache")}) : son flux
 * s'allonge à chaque connexion, le cache évite de le rejouer à chaque commande. Local à l'instance (le routage distribué
 * sert un agrégat depuis le même nœud), à références faibles : éviction sous pression mémoire, rechargement transparent.
 */
@Configuration
public class PlayerAxonConfiguration {

    @Bean
    public Cache playerPresenceAggregateCache() {
        return new WeakReferenceCache();
    }
}

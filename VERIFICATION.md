# Vérifications après corrections

Vérifications exécutées le 6 décembre 2026 avec Java 21, Node.js 22 et Docker Desktop démarré.

## Corrections

Options JVM explicites pour les images Confluent 7.3.0, afin de contourner leur erreur de détection cgroups sur Docker récent. Limites de heap explicites ; clé Compose version obsolète retirée. Le flux analytics attend la disponibilité du store au démarrage/rééquilibrage au lieu de terminer en erreur ; les itérateurs sont fermés. Un test de régression couvre cette reprise.

## Tests Maven

Commande : `mvnw.cmd -B -ntp test`, exécutée dans chaque module.

| Module | Résultat | Tests |
|---|---|---|
| root | Succès | 1, Failures: 0, Errors: 0, Skipped: 0 |

Test supplémentaire : `mvnw.cmd -B -ntp -Dtest=PageEventControllerTests test` : succès (1 test). Le store est simulé indisponible au premier tick, puis disponible ; le test vérifie le compteur produit et la fermeture de l’itérateur.

## Vérifications avec services réels

- Real Kafka broker: HTTP producer publishes R2; supplier/Streams window store produces live analytics SSE counters

Les conteneurs de vérification sont isolés des projets existants. Ports utilisés : PostgreSQL 15432, MySQL 13306, Axon 18124/18024, Kafka 19092, Keycloak 18080. Les applications sont lancées avec des surcharges locales de ports et de connexions ; les bases existantes ne sont pas modifiées.

## Portée et limites

Les tests autonomes ne remplacent pas les scénarios avec services réels. Les scénarios ci-dessus sont des tests de bon fonctionnement ciblés, pas une validation exhaustive de tous les cas métier, de la charge ni du déploiement en production. Aucun test navigateur de bout en bout n’a été exécuté.

Historique d’origine conservé sur la branche d’archive ; avis tiers conservés. Aucune licence nouvelle ajoutée. Les identifiants du realm Keycloak importé sont des données publiques de démonstration locale, jamais à réutiliser en production. Les anciennes captures restent dans l’historique ; révoquer tout secret réel qui y aurait figuré.

## Nouvel import de main

La branche principale utilise désormais deux nouveaux commits d'import et de documentation. L'ancien historique est intégralement conservé sur [archive/history-before-import-20261206215103](https://github.com/abdoheddaya/kafka-spring-cloud-stream/tree/archive/history-before-import-20261206215103), au commit `4ff978f23774a59aead1856bce4e892862361600`. Ce changement ne modifie pas le code validé ci-dessus et ne réattribue aucun ancien commit.

# Vérifications de cette adaptation

Vérifications exécutées le 6 décembre 2026 avec Java 21. Commande Maven : `mvnw.cmd -B -ntp test` dans chaque module (le wrapper fourni par un autre projet est utilisé pour le POM racine sans wrapper de ecom-ms-app).

## Résultats Maven

### root

- Résultat : succès.
- Tests run: 1, Failures: 0, Errors: 0, Skipped: 0

```text
[ERROR] Surefire is going to kill self fork JVM. The exit has elapsed 30 seconds after System.exit(0).
```

## Contrôles statiques et limites

- Cohérence des chemins et des espaces de noms Java, XML des POM, liens locaux Markdown et `git diff --check` : succès.
- Maven Wrapper et ses avis de tiers : inchangés.
- Historique d’origine conservé ; seules les modifications de cette adaptation sont attribuées au responsable du dépôt.
- Les dépendances externes, les versions de frameworks et la logique métier n’ont pas été mises à niveau dans le cadre de cette adaptation.
- `docker compose config --quiet` : succès ; avertissement de clé `version` obsolète pour Kafka.
- Le moteur Docker local est arrêté : aucun scénario fonctionnel complet avec conteneurs n’a été validé.
- Les captures historiques sont retirées de la version courante pour éviter la republication de données personnelles et de secrets de démonstration. Elles restent dans l’historique conservé ; révoquer tout identifiant réel qui y aurait figuré.
- Aucune licence de projet trouvée ni licence ajoutée : publication sur la base de l’autorisation déclarée.
- Le dépôt de destination ne présentait aucune référence Git avant l’import.

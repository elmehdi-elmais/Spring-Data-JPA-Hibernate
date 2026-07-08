# Spring Data JPA / Hibernate

## Présentation

Ce projet illustre l'utilisation de **Spring Data JPA** avec **Hibernate** pour gérer la persistance des données dans une application Spring Boot. L'exemple utilise une entité `Product`, avec une base de données **H2** en mémoire pour les tests.

L'objectif est de comprendre comment **JPA (Java Persistence API)** et **Hibernate** (son implémentation la plus utilisée) permettent de manipuler des objets Java directement liés à des tables en base de données, sans écrire de SQL manuellement dans la majorité des cas.

## C'est quoi JPA et Hibernate ?

- **JPA** : une spécification Java qui définit comment mapper des classes Java à des tables de base de données (ORM — *Object-Relational Mapping*). JPA n'est qu'une interface, elle ne fait rien toute seule.
- **Hibernate** : l'implémentation la plus connue de JPA. C'est Hibernate qui traduit réellement les objets Java en requêtes SQL, et inversement.
- **Spring Data JPA** : une couche au-dessus de JPA/Hibernate, fournie par Spring, qui simplifie encore plus le travail en générant automatiquement les requêtes CRUD à partir d'interfaces.

## Structure du projet

```
src/main/java/com/jcore/
├── entities/
│   └── Product.java            → entité JPA mappée à une table
├── repository/
│   └── ProductRepository.java  → interface Spring Data JPA (CRUD + requêtes personnalisées)
├── web/
│   └── ProductRestService.java → contrôleur REST exposant les produits
└── AppApplication.java          → point d'entrée + tests CRUD via CommandLineRunner

src/main/resources/
└── application.properties      → configuration de la base de données H2
```

## L'entité `Product`

```java
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;
    private int quantity;
}
```

- `@Entity` : indique à Hibernate que cette classe doit être mappée à une table
- `@Id` : définit la clé primaire
- `@GeneratedValue` : la clé primaire est générée automatiquement par la base de données

## Le repository `ProductRepository`

```java
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContains(String name);

    @Query("SELECT p FROM Product p WHERE p.name LIKE :x")
    List<Product> search(@Param("x") String name);

    List<Product> findByPriceGreaterThan(Double price);

    @Query("SELECT p FROM Product p WHERE p.price > :x")
    List<Product> searchByPrice(@Param("x") Double price);
}
```

En étendant `JpaRepository<Product, Long>`, on obtient **gratuitement** toutes les méthodes CRUD de base (`save`, `findAll`, `findById`, `deleteById`...) sans écrire une seule ligne de code. C'est Spring qui génère l'implémentation à l'exécution.

### Deux façons d'écrire des requêtes personnalisées

1. **Méthodes dérivées** (*derived queries*) : Spring lit le nom de la méthode et génère automatiquement la requête.
   ```java
   List<Product> findByNameContains(String name);
   List<Product> findByPriceGreaterThan(Double price);
   ```

2. **JPQL** (*Java Persistence Query Language*) : requêtes écrites à la main, mais en manipulant des **entités Java**, pas des tables SQL directement.
   ```java
   @Query("SELECT p FROM Product p WHERE p.name LIKE :x")
   List<Product> search(@Param("x") String name);
   ```

## Le contrôleur REST `ProductRestService`

```java
@RestController
public class ProductRestService {

    @Autowired
    private ProductRepository productRepository;

    // Consulter tous les produits
    @GetMapping("/products")
    public List<Product> products() {
        return productRepository.findAll();
    }

    // Consulter un seul produit
    @GetMapping("/products/{id}")
    public Product findProduct(@PathVariable Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // Ajouter un produit
    @PostMapping("/products")
    public Product saveProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }

    // Modifier un produit
    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        return productRepository.save(product);
    }

    // Supprimer un produit
    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
    }
}
```

- `@RestController` : indique que cette classe expose des endpoints HTTP retournant directement du JSON
- `@GetMapping` : consulter (liste ou un seul élément)
- `@PostMapping` : créer une nouvelle ressource
- `@PutMapping` : mettre à jour une ressource existante
- `@DeleteMapping` : supprimer une ressource
- `@RequestBody` : indique que les données du produit arrivent dans le corps de la requête HTTP (format JSON), pas dans l'URL

### Pourquoi `save()` sert à la fois pour ajouter et modifier

`JpaRepository.save()` a un comportement intelligent :
- Si l'objet n'a **pas d'id** (ou un id qui n'existe pas encore en base) → Hibernate fait un `INSERT`
- Si l'objet a un **id qui existe déjà** → Hibernate fait un `UPDATE`

C'est pour cette raison qu'`updateProduct` fonctionne : on force l'id de l'URL sur l'objet reçu, puis `save()` détecte que cet id existe déjà et effectue une mise à jour au lieu d'une création.

### Tester les endpoints d'écriture (POST, PUT, DELETE)

Contrairement à `GET`, ces méthodes ne peuvent pas être testées juste en tapant l'URL dans le navigateur. Il faut un outil comme **Postman**, ou `curl` en ligne de commande :

```bash
# Ajouter un produit
curl -X POST http://localhost:8085/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Clavier","price":250,"quantity":15}'

# Modifier le produit avec id=1
curl -X PUT http://localhost:8085/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Clavier mécanique","price":300,"quantity":10}'

# Supprimer le produit avec id=1
curl -X DELETE http://localhost:8085/products/1
```

## Configuration de la base H2

```properties
server.port=8085
spring.datasource.url=jdbc:h2:mem:products-db
spring.h2.console.enabled=true
```

- `jdbc:h2:mem:products-db` : base H2 stockée **en mémoire** (les données sont perdues à chaque redémarrage)
- `spring.h2.console.enabled=true` : active une interface web pour consulter la base directement dans le navigateur

## Migration vers MySQL

H2 est pratique pour développer rapidement, mais les données sont perdues à chaque redémarrage. Pour une base **persistante**, on migre vers MySQL.

### Dépendance à ajouter dans `pom.xml`

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

La dépendance `h2` peut être retirée (ou gardée en `scope test` si on veut continuer à tester avec H2 en parallèle).

### Configuration `application.properties` pour MySQL

```properties
server.port=8085

# ==== Configuration MySQL ====
spring.datasource.url=jdbc:mysql://localhost:3306/products_db?createDatabaseIfNotExist=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

| Propriété | Rôle |
|---|---|
| `spring.datasource.url` | URL de connexion à MySQL. `createDatabaseIfNotExist=true` crée automatiquement la base si elle n'existe pas |
| `spring.datasource.username` / `password` | Identifiants MySQL (à adapter selon la configuration locale) |
| `spring.datasource.driver-class-name` | Pilote JDBC utilisé pour se connecter à MySQL |
| `spring.jpa.hibernate.ddl-auto=update` | Hibernate crée/met à jour automatiquement les tables à partir des entités |
| `spring.jpa.properties.hibernate.dialect` | Indique à Hibernate de générer du SQL compatible spécifiquement avec MySQL |

### Point clé de cette migration

Grâce à l'abstraction apportée par **JPA/Hibernate**, aucun changement n'est nécessaire dans `Product.java`, `ProductRepository.java` ou `ProductRestService.java`. Seule la configuration de connexion change — c'est exactement le même principe de découplage vu avec l'injection de dépendances : le code métier ne dépend jamais d'une technologie de stockage précise.

### Prérequis avant de lancer avec MySQL

Le serveur MySQL doit être démarré en local (via XAMPP, MAMP, `mysqld`, ou un conteneur Docker) et accessible sur le port `3306`, sinon l'application échouera au démarrage avec une erreur de connexion.

## Résultats obtenus

### Console H2 — visualisation de la base de données

![Console H2](image.png)

La console H2, accessible sur `http://localhost:8085/h2-console`, permet de voir directement la table `PRODUCT` générée automatiquement par Hibernate à partir de l'entité `Product`, ainsi que les données insérées par le `CommandLineRunner`.

### Endpoint `/products` — liste de tous les produits

![Tous les produits](image-2.png)

Ce résultat est retourné par Spring au format JSON, généré automatiquement à partir de la liste d'objets `Product` renvoyée par `productRepository.findAll()`.

### Endpoint `/products/{id}` — un seul produit

![Un seul produit](image-1.png)

Ce résultat montre un produit unique, récupéré via `productRepository.findById(id)`, exposé par l'endpoint `/products/{id}`.

## Comment exécuter le projet

```bash
./mvnw clean install
./mvnw spring-boot:run
```

Puis ouvrir dans le navigateur :
- `http://localhost:8085/products` → liste des produits
- `http://localhost:8085/products/1` → un produit précis
- `http://localhost:8085/h2-console` → console de la base de données

## Ce qu'on apprend avec ce projet

- Le mapping objet-relationnel avec `@Entity`, `@Id`, `@GeneratedValue`
- L'utilisation de `JpaRepository` pour éviter d'écrire du code CRUD répétitif
- La différence entre requêtes dérivées (basées sur le nom de méthode) et requêtes JPQL personnalisées
- L'exposition de données via une API REST simple avec `@RestController`
- L'utilisation d'une base H2 en mémoire pour le développement et les tests rapides
- La migration d'une base H2 vers MySQL sans modifier le code métier, grâce à l'abstraction JPA/Hibernate

## Auteur

Projet réalisé dans le cadre du module **Architecture JEE et Systèmes Distribués** — Master M1.
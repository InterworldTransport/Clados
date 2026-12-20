# Clados

Clados (CLifford Algebra Derived ObjectS) is a Java library for computations with Clifford algebras and geometric-algebra multivectors. It provides number and coefficient types, algebra and geometry structures, and tools for working with single multivectors and aggregates.

## What it contains

- **`cladosF`**: coefficient and field types, including single- and double-precision real and complex numbers, plus unit labels (`Cardinal`).
- **`cladosG`**: geometric-algebra structures such as bases, blades, Clifford products, and multivectors.
- **`Monad`**: Clados's name for a multivector.
- **`Nyad`**: an aggregate of monads that share a common reference frame (`Foot`); its monads may belong to different algebras.
- **Export and exception packages**: JSON/XML exporters and domain-specific exceptions.

Clados is intended as a library for applications that model with geometric algebra. The API and project are evolving; consult the source and tests for current behavior.

## Requirements

- Java 21 or later
- Maven, or use the included Maven Wrapper

The project is configured for Java 21 and its CI workflow verifies builds with Eclipse Temurin 21 and 25.

## Build and test

From the repository root, run:

```sh
./mvnw --batch-mode verify
```

## Use as a Maven dependency

The project POM currently declares version `2.0.0` and configures GitHub Packages as its Maven distribution repository. **The package has not been published yet**, so the dependency below will resolve only after that version is published and your GitHub account has permission to read it.

Add the repository and dependency to your application's `pom.xml`:

```xml
<repositories>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/interworldtransport/clados</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>org.interworldtransport.clados</groupId>
    <artifactId>clados</artifactId>
    <version>2.0.0</version>
  </dependency>
</dependencies>
```

GitHub Packages Maven access requires authentication. Configure a personal access token (classic) with `read:packages` in your Maven `settings.xml`; keep the token out of source control:

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>YOUR_TOKEN_WITH_READ_PACKAGES</password>
    </server>
  </servers>
</settings>
```

Store this in your user Maven configuration (typically `~/.m2/settings.xml`) and replace the placeholders locally. Do not commit credentials.

## License

Clados is licensed under the [GNU Affero General Public License v3.0 or later](https://www.gnu.org/licenses/agpl-3.0.html). See [`GNU_AGPL_v3_license.txt`](GNU_AGPL_v3_license.txt).

## Contributing and support

- [Source repository](https://github.com/InterworldTransport/Clados)
- [Report a bug or request a feature](https://github.com/InterworldTransport/Clados/issues)

Please check existing issues before opening a new one.

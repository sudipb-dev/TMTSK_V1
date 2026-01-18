# TMTSK Microservices - Maven Commands Reference

## Common Maven Commands

### Build Commands

#### Clean Build All Modules
```bash
mvn clean install
```

#### Build Without Tests
```bash
mvn clean install -DskipTests
```

#### Build Specific Module
```bash
mvn -pl login-service clean install
```

#### Build Multiple Modules
```bash
mvn -pl common,api-gateway,login-service clean install
```

#### Build with Dependencies
```bash
mvn -pl admin-service -am clean install
```

#### Package as JAR
```bash
mvn clean package

# Specific module
mvn -pl login-service clean package
```

### Running Services

#### Using Spring Boot Maven Plugin
```bash
# From service directory
cd login-service
mvn spring-boot:run

# With system properties
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# With environment variables
mvn spring-boot:run -Dspring-boot.run.environment-variables.JAVA_OPTS="-Xmx512m"
```

#### Running JAR File
```bash
# Build JAR first
mvn clean package

# Run JAR
java -jar target/login-service-1.0.0.jar

# Run with custom port
java -jar target/login-service-1.0.0.jar --server.port=9081

# Run with custom database
java -jar target/login-service-1.0.0.jar \
  --spring.datasource.url=jdbc:mysql://localhost:3306/custom_db
```

### Testing Commands

#### Run All Tests
```bash
mvn test

# Specific module
mvn -pl login-service test
```

#### Run Specific Test Class
```bash
mvn test -Dtest=LoginServiceTest
```

#### Run Specific Test Method
```bash
mvn test -Dtest=LoginServiceTest#testLogin
```

#### Skip Tests
```bash
mvn clean install -DskipTests
```

#### Run Tests with Coverage
```bash
mvn clean test jacoco:report
```

### Cleaning Commands

#### Clean Build Artifacts
```bash
mvn clean
```

#### Clean Specific Module
```bash
mvn -pl login-service clean
```

#### Remove Local Dependencies
```bash
rm -rf ~/.m2/repository
mvn clean install
```

### Dependency Management

#### Display Dependency Tree
```bash
mvn dependency:tree

# Specific module
mvn -pl login-service dependency:tree
```

#### Display Dependency Tree with Conflicts
```bash
mvn dependency:tree -Dverbose
```

#### Download Dependencies
```bash
mvn dependency:resolve
```

#### Check for Dependency Updates
```bash
mvn versions:display-dependency-updates
```

#### Update Dependencies
```bash
mvn versions:use-latest-versions
```

#### Analyze Dependencies (Find unused)
```bash
mvn dependency:analyze
```

### Compilation Commands

#### Compile All Modules
```bash
mvn compile

# Specific module
mvn -pl login-service compile
```

#### Compile with Debug Info
```bash
mvn compile -X
```

### Documentation

#### Generate Site Documentation
```bash
mvn site
```

#### Generate JavaDoc
```bash
mvn javadoc:javadoc

# Generate for specific module
mvn -pl login-service javadoc:javadoc
```

#### View Generated Documentation
```bash
# After running site generation
open target/site/index.html
```

### Verification Commands

#### Check Code Style
```bash
mvn checkstyle:check
```

#### Find Bugs
```bash
mvn findbugs:check
```

#### Static Code Analysis
```bash
mvn sonar:sonar
```

### Advanced Commands

#### Update Project Version
```bash
mvn versions:set -DnewVersion=2.0.0
```

#### Generate from Archetype
```bash
mvn archetype:generate \
  -DgroupId=com.tmtsk \
  -DartifactId=new-service \
  -DarchetypeArtifactId=maven-archetype-quickstart
```

#### Assembly Plugin (Create Distribution)
```bash
mvn assembly:assembly
```

#### Execute Specific Goal
```bash
mvn org.springframework.boot:spring-boot-maven-plugin:run
```

### Debugging

#### Debug Build
```bash
mvn clean install -X
```

#### Skip Running Tests but Run Them Later
```bash
mvn clean install -DskipTests
mvn test
```

#### Print Active Profiles
```bash
mvn help:active-profiles
```

#### Print Effective POM
```bash
mvn help:effective-pom

# Output to file
mvn help:effective-pom > effective-pom.xml
```

#### Display Help for Specific Goal
```bash
mvn help:describe -Dplugin=spring-boot-maven-plugin
```

### Build Profiles

#### Build with Specific Profile
```bash
mvn clean install -Pdev

# Multiple profiles
mvn clean install -Pdev,integration-tests
```

#### List Available Profiles
```bash
mvn help:active-profiles
```

### Repository Commands

#### Deploy to Repository
```bash
mvn deploy
```

#### Deploy Specific Artifact
```bash
mvn deploy:deploy-file \
  -DgroupId=com.tmtsk \
  -DartifactId=my-jar \
  -Dversion=1.0.0 \
  -Dpackaging=jar \
  -Dfile=path/to/jar
```

#### Install Local JAR
```bash
mvn install:install-file \
  -Dfile=path/to/jar \
  -DgroupId=com.tmtsk \
  -DartifactId=my-jar \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

## Maven Settings

### Common Settings (in ~/.m2/settings.xml)

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>USERNAME</username>
      <password>PERSONAL_ACCESS_TOKEN</password>
    </server>
    <server>
      <id>central</id>
      <username>USERNAME</username>
      <password>PASSWORD</password>
    </server>
  </servers>

  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <name>Aliyun Repository</name>
      <url>https://maven.aliyun.com/repository/central</url>
    </mirror>
  </mirrors>

  <properties>
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
  </properties>
</settings>
```

## Performance Tips

### Faster Builds

#### Use Parallel Build
```bash
mvn clean install -T 1C
# -T 1C = 1 thread per core
# -T 1.5C = 1.5 threads per core
```

#### Skip Tests
```bash
mvn clean install -DskipTests
```

#### Offline Mode (Use Cached Dependencies)
```bash
mvn clean install -o
```

#### Use Up-to-Date Check
```bash
mvn clean install -am
# -am = Also Make (build dependencies)
```

### Memory Configuration

#### Increase Memory for Maven
```bash
export MAVEN_OPTS="-Xmx1024m -XX:MaxPermSize=512m"
mvn clean install
```

## Troubleshooting Maven

### Issue: "Plugin Not Found"
```bash
# Clear plugin cache
rm -rf ~/.m2/repository/org/apache/maven/plugins
mvn clean install
```

### Issue: "Out of Memory"
```bash
# Increase heap size
export MAVEN_OPTS="-Xmx2048m"
mvn clean install
```

### Issue: Slow Download
```bash
# Use mirror in settings.xml
# Or add repository in pom.xml:
<repositories>
  <repository>
    <id>aliyun</id>
    <url>https://maven.aliyun.com/repository/central</url>
  </repository>
</repositories>
```

### Issue: Offline Build Fails
```bash
# Go online and download dependencies
mvn dependency:resolve

# Then use offline
mvn clean install -o
```

## Useful Maven Plugins

### Spring Boot Maven Plugin
```bash
mvn spring-boot:run
mvn spring-boot:start
mvn spring-boot:stop
mvn spring-boot:build-image
```

### Assembly Plugin
```bash
mvn assembly:single
```

### Shade Plugin (Create Uber JAR)
```bash
mvn shade:shade
```

### Maven Wrapper (Don't need Maven installed)
```bash
# Create wrapper
mvn -N io.takari:maven:wrapper

# Use wrapper
./mvnw clean install
```

## Batch Commands for All Services

### Build All and Install Locally
```bash
#!/bin/bash
cd TMTSK
mvn clean install -DskipTests

# Build individual JARs
mvn -pl api-gateway,login-service,master-service,admin-service clean package -DskipTests
```

### Start All Services (Background)
```bash
#!/bin/bash
cd api-gateway && mvn spring-boot:run > logs/gateway.log 2>&1 &
cd ../login-service && mvn spring-boot:run > logs/login.log 2>&1 &
cd ../master-service && mvn spring-boot:run > logs/master.log 2>&1 &
cd ../admin-service && mvn spring-boot:run > logs/admin.log 2>&1 &
echo "All services started"
```

### Stop All Services
```bash
#!/bin/bash
pkill -f "mvn spring-boot:run"
echo "All services stopped"
```

## Maven Cheat Sheet Summary

```
# Build & Test
mvn clean install                    # Full build with tests
mvn clean install -DskipTests        # Skip tests
mvn clean package                    # Just package
mvn test                             # Run tests

# Run
mvn spring-boot:run                  # Run service

# Analysis
mvn dependency:tree                  # Show dependencies
mvn dependency:analyze               # Find unused deps
mvn help:effective-pom               # Show resolved POM

# Performance
mvn clean install -T 1C              # Parallel build
mvn clean install -o                 # Offline mode
export MAVEN_OPTS="-Xmx2048m"       # More memory

# Troubleshooting
mvn clean install -X                 # Debug output
mvn dependency:resolve               # Download deps
rm -rf ~/.m2/repository              # Clear cache
```

---

**Pro Tips:**
1. Always use `mvn clean` before full rebuild
2. Use `mvn install -DskipTests` for faster iteration
3. Use parallel build (`-T 1C`) on multi-core systems
4. Check `dependency:tree` to understand build dependencies
5. Use `.mvn/jvm.config` for persistent JVM settings

**Reference:** https://maven.apache.org/guides/

# Technology licenses

ExpenseTracker's own code and original README illustrations are licensed under [MIT](../LICENSE). The tables below identify the terms declared by the upstream projects.

## Runtime, infrastructure and services

| Component | License or service terms |
| --- | --- |
| Java 21 / Eclipse Temurin | [OpenJDK GPL v2 with Classpath Exception](https://openjdk.org/legal/gplv2+ce.html) |
| PostgreSQL server | [PostgreSQL License](https://www.postgresql.org/about/licence/) |
| Redis server (Compose uses the floating 7-alpine tag) | [Redis licensing by version](https://redis.io/legal/licenses/). Through 7.2, BSD-3-Clause. For 7.4, RSALv2 or SSPLv1. |
| Maven and Maven Wrapper | [Apache-2.0](https://maven.apache.org/ref/current/maven-core/licenses.html) |
| Docker Engine (Moby) and Compose | [Moby Apache-2.0](https://github.com/moby/moby/blob/master/LICENSE), [Compose Apache-2.0](https://github.com/docker/compose/blob/main/LICENSE). [Docker Desktop terms](https://www.docker.com/legal/docker-subscription-service-agreement/) apply separately. |
| Node.js and npm CLI | [Node.js MIT and bundled notices](https://github.com/nodejs/node/blob/main/LICENSE), [npm Artistic-2.0 and bundled notices](https://github.com/npm/cli/blob/latest/LICENSE) |
| CI actions | [actions/checkout MIT](https://github.com/actions/checkout/blob/v4/LICENSE), [actions/setup-java MIT](https://github.com/actions/setup-java/blob/v4/LICENSE), [GitHub service terms](https://docs.github.com/en/site-policy/github-terms/github-terms-of-service) |
| Optional Gemini and mail delivery | [Gemini API terms](https://ai.google.dev/gemini-api/terms), [Mailtrap terms](https://mailtrap.io/terms/) |

## Verification tools

| Component | Upstream license |
| --- | --- |
| Testcontainers for Java | [MIT](https://github.com/testcontainers/testcontainers-java/blob/main/LICENSE) |
| JaCoCo | [EPL-2.0](https://www.jacoco.org/jacoco/trunk/doc/license.html) |
| Grafana k6 | [AGPL-3.0](https://github.com/grafana/k6/blob/master/LICENSE.md) |
| Grafana setup-k6 action | [Upstream license](https://github.com/grafana/setup-k6-action/blob/main/LICENSE) |
| Actions artifact upload and Node setup | [upload-artifact MIT](https://github.com/actions/upload-artifact/blob/main/LICENSE), [setup-node MIT](https://github.com/actions/setup-node/blob/main/LICENSE) |

## Java dependencies

Spring Boot starters, Spring Security Test, springdoc-openapi and JJWT declare Apache-2.0. The table lists the JARs from the Maven test classpath, including runtime and test dependencies. Links point to their published Maven metadata. License names come from each POM or its parent.

| Artifact | Version | Declared license |
| --- | --- | --- |
| [ch.qos.logback:logback-classic](https://central.sonatype.com/artifact/ch.qos.logback/logback-classic/1.5.18) | 1.5.18 | Eclipse Public License - v 1.0, GNU Lesser General Public License |
| [ch.qos.logback:logback-core](https://central.sonatype.com/artifact/ch.qos.logback/logback-core/1.5.18) | 1.5.18 | Eclipse Public License - v 1.0, GNU Lesser General Public License |
| [com.fasterxml:classmate](https://central.sonatype.com/artifact/com.fasterxml/classmate/1.7.0) | 1.7.0 | Apache License, Version 2.0 |
| [com.fasterxml.jackson.core:jackson-annotations](https://central.sonatype.com/artifact/com.fasterxml.jackson.core/jackson-annotations/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.fasterxml.jackson.core:jackson-core](https://central.sonatype.com/artifact/com.fasterxml.jackson.core/jackson-core/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.fasterxml.jackson.core:jackson-databind](https://central.sonatype.com/artifact/com.fasterxml.jackson.core/jackson-databind/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.fasterxml.jackson.dataformat:jackson-dataformat-yaml](https://central.sonatype.com/artifact/com.fasterxml.jackson.dataformat/jackson-dataformat-yaml/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.fasterxml.jackson.datatype:jackson-datatype-jdk8](https://central.sonatype.com/artifact/com.fasterxml.jackson.datatype/jackson-datatype-jdk8/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.fasterxml.jackson.datatype:jackson-datatype-jsr310](https://central.sonatype.com/artifact/com.fasterxml.jackson.datatype/jackson-datatype-jsr310/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.fasterxml.jackson.module:jackson-module-parameter-names](https://central.sonatype.com/artifact/com.fasterxml.jackson.module/jackson-module-parameter-names/2.19.1) | 2.19.1 | The Apache Software License, Version 2.0 |
| [com.h2database:h2](https://central.sonatype.com/artifact/com.h2database/h2/2.3.232) | 2.3.232 | MPL 2.0, EPL 1.0 |
| [com.jayway.jsonpath:json-path](https://central.sonatype.com/artifact/com.jayway.jsonpath/json-path/2.9.0) | 2.9.0 | The Apache Software License, Version 2.0 |
| [com.sun.istack:istack-commons-runtime](https://central.sonatype.com/artifact/com.sun.istack/istack-commons-runtime/4.1.2) | 4.1.2 | Eclipse Distribution License - v 1.0 |
| [com.vaadin.external.google:android-json](https://central.sonatype.com/artifact/com.vaadin.external.google/android-json/0.0.20131108.vaadin1) | 0.0.20131108.vaadin1 | Apache License 2.0 |
| [com.zaxxer:HikariCP](https://central.sonatype.com/artifact/com.zaxxer/HikariCP/6.3.0) | 6.3.0 | The Apache Software License, Version 2.0 |
| [io.jsonwebtoken:jjwt-api](https://central.sonatype.com/artifact/io.jsonwebtoken/jjwt-api/0.11.5) | 0.11.5 | Apache License, Version 2.0 |
| [io.jsonwebtoken:jjwt-impl](https://central.sonatype.com/artifact/io.jsonwebtoken/jjwt-impl/0.11.5) | 0.11.5 | Apache License, Version 2.0 |
| [io.jsonwebtoken:jjwt-jackson](https://central.sonatype.com/artifact/io.jsonwebtoken/jjwt-jackson/0.11.5) | 0.11.5 | Apache License, Version 2.0 |
| [io.lettuce:lettuce-core](https://central.sonatype.com/artifact/io.lettuce/lettuce-core/6.6.0.RELEASE) | 6.6.0.RELEASE | MIT |
| [io.micrometer:micrometer-commons](https://central.sonatype.com/artifact/io.micrometer/micrometer-commons/1.15.1) | 1.15.1 | The Apache Software License, Version 2.0 |
| [io.micrometer:micrometer-core](https://central.sonatype.com/artifact/io.micrometer/micrometer-core/1.15.1) | 1.15.1 | The Apache Software License, Version 2.0 |
| [io.micrometer:micrometer-jakarta9](https://central.sonatype.com/artifact/io.micrometer/micrometer-jakarta9/1.15.1) | 1.15.1 | The Apache Software License, Version 2.0 |
| [io.micrometer:micrometer-observation](https://central.sonatype.com/artifact/io.micrometer/micrometer-observation/1.15.1) | 1.15.1 | The Apache Software License, Version 2.0 |
| [io.netty:netty-buffer](https://central.sonatype.com/artifact/io.netty/netty-buffer/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.netty:netty-codec](https://central.sonatype.com/artifact/io.netty/netty-codec/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.netty:netty-common](https://central.sonatype.com/artifact/io.netty/netty-common/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.netty:netty-handler](https://central.sonatype.com/artifact/io.netty/netty-handler/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.netty:netty-resolver](https://central.sonatype.com/artifact/io.netty/netty-resolver/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.netty:netty-transport](https://central.sonatype.com/artifact/io.netty/netty-transport/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.netty:netty-transport-native-unix-common](https://central.sonatype.com/artifact/io.netty/netty-transport-native-unix-common/4.1.122.Final) | 4.1.122.Final | Apache License, Version 2.0 |
| [io.projectreactor:reactor-core](https://central.sonatype.com/artifact/io.projectreactor/reactor-core/3.7.7) | 3.7.7 | Apache License, Version 2.0 |
| [io.smallrye:jandex](https://central.sonatype.com/artifact/io.smallrye/jandex/3.2.0) | 3.2.0 | Apache License, Version 2.0 |
| [io.swagger.core.v3:swagger-annotations-jakarta](https://central.sonatype.com/artifact/io.swagger.core.v3/swagger-annotations-jakarta/2.2.30) | 2.2.30 | Apache License 2.0 |
| [io.swagger.core.v3:swagger-core-jakarta](https://central.sonatype.com/artifact/io.swagger.core.v3/swagger-core-jakarta/2.2.30) | 2.2.30 | Apache License 2.0 |
| [io.swagger.core.v3:swagger-models-jakarta](https://central.sonatype.com/artifact/io.swagger.core.v3/swagger-models-jakarta/2.2.30) | 2.2.30 | Apache License 2.0 |
| [jakarta.activation:jakarta.activation-api](https://central.sonatype.com/artifact/jakarta.activation/jakarta.activation-api/2.1.3) | 2.1.3 | EDL 1.0 |
| [jakarta.annotation:jakarta.annotation-api](https://central.sonatype.com/artifact/jakarta.annotation/jakarta.annotation-api/2.1.1) | 2.1.1 | EPL 2.0, GPL2 w/ CPE |
| [jakarta.inject:jakarta.inject-api](https://central.sonatype.com/artifact/jakarta.inject/jakarta.inject-api/2.0.1) | 2.0.1 | The Apache Software License, Version 2.0 |
| [jakarta.persistence:jakarta.persistence-api](https://central.sonatype.com/artifact/jakarta.persistence/jakarta.persistence-api/3.1.0) | 3.1.0 | Eclipse Public License v. 2.0, Eclipse Distribution License v. 1.0 |
| [jakarta.transaction:jakarta.transaction-api](https://central.sonatype.com/artifact/jakarta.transaction/jakarta.transaction-api/2.0.1) | 2.0.1 | EPL 2.0, GPL2 w/ CPE |
| [jakarta.validation:jakarta.validation-api](https://central.sonatype.com/artifact/jakarta.validation/jakarta.validation-api/3.0.2) | 3.0.2 | Apache License 2.0 |
| [jakarta.xml.bind:jakarta.xml.bind-api](https://central.sonatype.com/artifact/jakarta.xml.bind/jakarta.xml.bind-api/4.0.2) | 4.0.2 | Eclipse Distribution License - v 1.0 |
| [net.bytebuddy:byte-buddy](https://central.sonatype.com/artifact/net.bytebuddy/byte-buddy/1.17.6) | 1.17.6 | Apache License, Version 2.0 |
| [net.bytebuddy:byte-buddy-agent](https://central.sonatype.com/artifact/net.bytebuddy/byte-buddy-agent/1.17.6) | 1.17.6 | Apache License, Version 2.0 |
| [net.minidev:accessors-smart](https://central.sonatype.com/artifact/net.minidev/accessors-smart/2.5.2) | 2.5.2 | The Apache Software License, Version 2.0 |
| [net.minidev:json-smart](https://central.sonatype.com/artifact/net.minidev/json-smart/2.5.2) | 2.5.2 | The Apache Software License, Version 2.0 |
| [org.antlr:antlr4-runtime](https://central.sonatype.com/artifact/org.antlr/antlr4-runtime/4.13.0) | 4.13.0 | BSD-3-Clause |
| [org.apache.commons:commons-lang3](https://central.sonatype.com/artifact/org.apache.commons/commons-lang3/3.17.0) | 3.17.0 | Apache-2.0 |
| [org.apache.logging.log4j:log4j-api](https://central.sonatype.com/artifact/org.apache.logging.log4j/log4j-api/2.24.3) | 2.24.3 | Apache-2.0 |
| [org.apache.logging.log4j:log4j-to-slf4j](https://central.sonatype.com/artifact/org.apache.logging.log4j/log4j-to-slf4j/2.24.3) | 2.24.3 | Apache-2.0 |
| [org.apache.tomcat.embed:tomcat-embed-core](https://central.sonatype.com/artifact/org.apache.tomcat.embed/tomcat-embed-core/10.1.42) | 10.1.42 | Apache License, Version 2.0 |
| [org.apache.tomcat.embed:tomcat-embed-el](https://central.sonatype.com/artifact/org.apache.tomcat.embed/tomcat-embed-el/10.1.42) | 10.1.42 | Apache License, Version 2.0 |
| [org.apache.tomcat.embed:tomcat-embed-websocket](https://central.sonatype.com/artifact/org.apache.tomcat.embed/tomcat-embed-websocket/10.1.42) | 10.1.42 | Apache License, Version 2.0 |
| [org.apiguardian:apiguardian-api](https://central.sonatype.com/artifact/org.apiguardian/apiguardian-api/1.1.2) | 1.1.2 | The Apache License, Version 2.0 |
| [org.aspectj:aspectjweaver](https://central.sonatype.com/artifact/org.aspectj/aspectjweaver/1.9.24) | 1.9.24 | Eclipse Public License - v 2.0 |
| [org.assertj:assertj-core](https://central.sonatype.com/artifact/org.assertj/assertj-core/3.27.3) | 3.27.3 | Apache-2.0 |
| [org.awaitility:awaitility](https://central.sonatype.com/artifact/org.awaitility/awaitility/4.2.2) | 4.2.2 | Apache 2.0 |
| [org.checkerframework:checker-qual](https://central.sonatype.com/artifact/org.checkerframework/checker-qual/3.49.3) | 3.49.3 | The MIT License |
| [org.eclipse.angus:angus-activation](https://central.sonatype.com/artifact/org.eclipse.angus/angus-activation/2.0.2) | 2.0.2 | EDL 1.0 |
| [org.eclipse.angus:jakarta.mail](https://central.sonatype.com/artifact/org.eclipse.angus/jakarta.mail/2.0.3) | 2.0.3 | EPL 2.0, GPL2 w/ CPE, EDL 1.0 |
| [org.glassfish.jaxb:jaxb-core](https://central.sonatype.com/artifact/org.glassfish.jaxb/jaxb-core/4.0.5) | 4.0.5 | Eclipse Distribution License - v 1.0 |
| [org.glassfish.jaxb:jaxb-runtime](https://central.sonatype.com/artifact/org.glassfish.jaxb/jaxb-runtime/4.0.5) | 4.0.5 | Eclipse Distribution License - v 1.0 |
| [org.glassfish.jaxb:txw2](https://central.sonatype.com/artifact/org.glassfish.jaxb/txw2/4.0.5) | 4.0.5 | Eclipse Distribution License - v 1.0 |
| [org.hamcrest:hamcrest](https://central.sonatype.com/artifact/org.hamcrest/hamcrest/3.0) | 3.0 | BSD-3-Clause |
| [org.hdrhistogram:HdrHistogram](https://central.sonatype.com/artifact/org.hdrhistogram/HdrHistogram/2.2.2) | 2.2.2 | Public Domain, per Creative Commons CC0, BSD-2-Clause |
| [org.hibernate.common:hibernate-commons-annotations](https://central.sonatype.com/artifact/org.hibernate.common/hibernate-commons-annotations/7.0.3.Final) | 7.0.3.Final | Apache License Version 2.0 |
| [org.hibernate.orm:hibernate-core](https://central.sonatype.com/artifact/org.hibernate.orm/hibernate-core/6.6.18.Final) | 6.6.18.Final | GNU Library General Public License v2.1 or later |
| [org.hibernate.validator:hibernate-validator](https://central.sonatype.com/artifact/org.hibernate.validator/hibernate-validator/8.0.2.Final) | 8.0.2.Final | Apache License 2.0 |
| [org.jboss.logging:jboss-logging](https://central.sonatype.com/artifact/org.jboss.logging/jboss-logging/3.6.1.Final) | 3.6.1.Final | Apache License 2.0 |
| [org.jspecify:jspecify](https://central.sonatype.com/artifact/org.jspecify/jspecify/1.0.0) | 1.0.0 | The Apache License, Version 2.0 |
| [org.junit.jupiter:junit-jupiter](https://central.sonatype.com/artifact/org.junit.jupiter/junit-jupiter/5.12.2) | 5.12.2 | Eclipse Public License v2.0 |
| [org.junit.jupiter:junit-jupiter-api](https://central.sonatype.com/artifact/org.junit.jupiter/junit-jupiter-api/5.12.2) | 5.12.2 | Eclipse Public License v2.0 |
| [org.junit.jupiter:junit-jupiter-engine](https://central.sonatype.com/artifact/org.junit.jupiter/junit-jupiter-engine/5.12.2) | 5.12.2 | Eclipse Public License v2.0 |
| [org.junit.jupiter:junit-jupiter-params](https://central.sonatype.com/artifact/org.junit.jupiter/junit-jupiter-params/5.12.2) | 5.12.2 | Eclipse Public License v2.0 |
| [org.junit.platform:junit-platform-commons](https://central.sonatype.com/artifact/org.junit.platform/junit-platform-commons/1.12.2) | 1.12.2 | Eclipse Public License v2.0 |
| [org.junit.platform:junit-platform-engine](https://central.sonatype.com/artifact/org.junit.platform/junit-platform-engine/1.12.2) | 1.12.2 | Eclipse Public License v2.0 |
| [org.latencyutils:LatencyUtils](https://central.sonatype.com/artifact/org.latencyutils/LatencyUtils/2.0.3) | 2.0.3 | Public Domain, per Creative Commons CC0 |
| [org.mockito:mockito-core](https://central.sonatype.com/artifact/org.mockito/mockito-core/5.17.0) | 5.17.0 | MIT |
| [org.mockito:mockito-junit-jupiter](https://central.sonatype.com/artifact/org.mockito/mockito-junit-jupiter/5.17.0) | 5.17.0 | MIT |
| [org.objenesis:objenesis](https://central.sonatype.com/artifact/org.objenesis/objenesis/3.3) | 3.3 | Apache License, Version 2.0 |
| [org.opentest4j:opentest4j](https://central.sonatype.com/artifact/org.opentest4j/opentest4j/1.3.0) | 1.3.0 | The Apache License, Version 2.0 |
| [org.ow2.asm:asm](https://central.sonatype.com/artifact/org.ow2.asm/asm/9.7.1) | 9.7.1 | BSD-3-Clause |
| [org.postgresql:postgresql](https://central.sonatype.com/artifact/org.postgresql/postgresql/42.7.7) | 42.7.7 | BSD-2-Clause |
| [org.reactivestreams:reactive-streams](https://central.sonatype.com/artifact/org.reactivestreams/reactive-streams/1.0.4) | 1.0.4 | MIT-0 |
| [org.skyscreamer:jsonassert](https://central.sonatype.com/artifact/org.skyscreamer/jsonassert/1.5.3) | 1.5.3 | The Apache Software License, Version 2.0 |
| [org.slf4j:jul-to-slf4j](https://central.sonatype.com/artifact/org.slf4j/jul-to-slf4j/2.0.17) | 2.0.17 | MIT |
| [org.slf4j:slf4j-api](https://central.sonatype.com/artifact/org.slf4j/slf4j-api/2.0.17) | 2.0.17 | MIT |
| [org.springdoc:springdoc-openapi-starter-common](https://central.sonatype.com/artifact/org.springdoc/springdoc-openapi-starter-common/2.8.9) | 2.8.9 | The Apache License, Version 2.0 |
| [org.springdoc:springdoc-openapi-starter-webmvc-api](https://central.sonatype.com/artifact/org.springdoc/springdoc-openapi-starter-webmvc-api/2.8.9) | 2.8.9 | The Apache License, Version 2.0 |
| [org.springdoc:springdoc-openapi-starter-webmvc-ui](https://central.sonatype.com/artifact/org.springdoc/springdoc-openapi-starter-webmvc-ui/2.8.9) | 2.8.9 | The Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-actuator](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-actuator/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-actuator-autoconfigure](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-actuator-autoconfigure/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-autoconfigure](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-autoconfigure/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-actuator](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-actuator/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-data-jpa](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-data-jpa/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-data-redis](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-data-redis/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-jdbc](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-jdbc/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-json](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-json/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-logging](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-logging/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-mail](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-mail/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-security](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-security/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-test](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-test/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-tomcat](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-tomcat/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-validation](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-validation/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-starter-web](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-web/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-test](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-test/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.boot:spring-boot-test-autoconfigure](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-test-autoconfigure/3.5.3) | 3.5.3 | Apache License, Version 2.0 |
| [org.springframework.data:spring-data-commons](https://central.sonatype.com/artifact/org.springframework.data/spring-data-commons/3.5.1) | 3.5.1 | Apache License, Version 2.0 |
| [org.springframework.data:spring-data-jpa](https://central.sonatype.com/artifact/org.springframework.data/spring-data-jpa/3.5.1) | 3.5.1 | Apache License, Version 2.0 |
| [org.springframework.data:spring-data-keyvalue](https://central.sonatype.com/artifact/org.springframework.data/spring-data-keyvalue/3.5.1) | 3.5.1 | Apache License, Version 2.0 |
| [org.springframework.data:spring-data-redis](https://central.sonatype.com/artifact/org.springframework.data/spring-data-redis/3.5.1) | 3.5.1 | Apache License, Version 2.0 |
| [org.springframework.security:spring-security-config](https://central.sonatype.com/artifact/org.springframework.security/spring-security-config/6.5.1) | 6.5.1 | Apache License, Version 2.0 |
| [org.springframework.security:spring-security-core](https://central.sonatype.com/artifact/org.springframework.security/spring-security-core/6.5.1) | 6.5.1 | Apache License, Version 2.0 |
| [org.springframework.security:spring-security-crypto](https://central.sonatype.com/artifact/org.springframework.security/spring-security-crypto/6.5.1) | 6.5.1 | Apache License, Version 2.0 |
| [org.springframework.security:spring-security-test](https://central.sonatype.com/artifact/org.springframework.security/spring-security-test/6.5.1) | 6.5.1 | Apache License, Version 2.0 |
| [org.springframework.security:spring-security-web](https://central.sonatype.com/artifact/org.springframework.security/spring-security-web/6.5.1) | 6.5.1 | Apache License, Version 2.0 |
| [org.springframework:spring-aop](https://central.sonatype.com/artifact/org.springframework/spring-aop/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-aspects](https://central.sonatype.com/artifact/org.springframework/spring-aspects/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-beans](https://central.sonatype.com/artifact/org.springframework/spring-beans/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-context](https://central.sonatype.com/artifact/org.springframework/spring-context/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-context-support](https://central.sonatype.com/artifact/org.springframework/spring-context-support/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-core](https://central.sonatype.com/artifact/org.springframework/spring-core/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-expression](https://central.sonatype.com/artifact/org.springframework/spring-expression/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-jcl](https://central.sonatype.com/artifact/org.springframework/spring-jcl/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-jdbc](https://central.sonatype.com/artifact/org.springframework/spring-jdbc/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-orm](https://central.sonatype.com/artifact/org.springframework/spring-orm/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-oxm](https://central.sonatype.com/artifact/org.springframework/spring-oxm/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-test](https://central.sonatype.com/artifact/org.springframework/spring-test/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-tx](https://central.sonatype.com/artifact/org.springframework/spring-tx/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-web](https://central.sonatype.com/artifact/org.springframework/spring-web/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.springframework:spring-webmvc](https://central.sonatype.com/artifact/org.springframework/spring-webmvc/6.2.8) | 6.2.8 | Apache License, Version 2.0 |
| [org.webjars:swagger-ui](https://central.sonatype.com/artifact/org.webjars/swagger-ui/5.21.0) | 5.21.0 | Apache-2.0 |
| [org.webjars:webjars-locator-lite](https://central.sonatype.com/artifact/org.webjars/webjars-locator-lite/1.1.0) | 1.1.0 | MIT |
| [org.xmlunit:xmlunit-core](https://central.sonatype.com/artifact/org.xmlunit/xmlunit-core/2.10.2) | 2.10.2 | The Apache Software License, Version 2.0 |
| [org.yaml:snakeyaml](https://central.sonatype.com/artifact/org.yaml/snakeyaml/2.4) | 2.4 | Apache License, Version 2.0 |
| [redis.clients.authentication:redis-authx-core](https://central.sonatype.com/artifact/redis.clients.authentication/redis-authx-core/0.1.1-beta2) | 0.1.1-beta2 | MIT |

## Frontend packages

Direct and transitive packages, including development and platform-specific dependencies, from the committed npm lockfile. Lucide uses ISC with MIT for portions derived from Feather.

| Package | Version | Declared license |
| --- | --- | --- |
| [@babel/code-frame](https://www.npmjs.com/package/@babel/code-frame/v/7.29.7) | 7.29.7 | MIT |
| [@babel/compat-data](https://www.npmjs.com/package/@babel/compat-data/v/7.29.7) | 7.29.7 | MIT |
| [@babel/core](https://www.npmjs.com/package/@babel/core/v/7.29.16) | 7.29.16 | MIT |
| [@babel/generator](https://www.npmjs.com/package/@babel/generator/v/7.29.16) | 7.29.16 | MIT |
| [@babel/helper-compilation-targets](https://www.npmjs.com/package/@babel/helper-compilation-targets/v/7.29.13) | 7.29.13 | MIT |
| [@babel/helper-globals](https://www.npmjs.com/package/@babel/helper-globals/v/7.29.7) | 7.29.7 | MIT |
| [@babel/helper-module-imports](https://www.npmjs.com/package/@babel/helper-module-imports/v/7.29.7) | 7.29.7 | MIT |
| [@babel/helper-module-transforms](https://www.npmjs.com/package/@babel/helper-module-transforms/v/7.29.16) | 7.29.16 | MIT |
| [@babel/helper-plugin-utils](https://www.npmjs.com/package/@babel/helper-plugin-utils/v/7.29.7) | 7.29.7 | MIT |
| [@babel/helper-string-parser](https://www.npmjs.com/package/@babel/helper-string-parser/v/7.29.15) | 7.29.15 | MIT |
| [@babel/helper-validator-identifier](https://www.npmjs.com/package/@babel/helper-validator-identifier/v/7.29.7) | 7.29.7 | MIT |
| [@babel/helper-validator-option](https://www.npmjs.com/package/@babel/helper-validator-option/v/7.29.7) | 7.29.7 | MIT |
| [@babel/helpers](https://www.npmjs.com/package/@babel/helpers/v/7.29.16) | 7.29.16 | MIT |
| [@babel/parser](https://www.npmjs.com/package/@babel/parser/v/7.29.15) | 7.29.15 | MIT |
| [@babel/plugin-transform-react-jsx-self](https://www.npmjs.com/package/@babel/plugin-transform-react-jsx-self/v/7.29.7) | 7.29.7 | MIT |
| [@babel/plugin-transform-react-jsx-source](https://www.npmjs.com/package/@babel/plugin-transform-react-jsx-source/v/7.29.7) | 7.29.7 | MIT |
| [@babel/template](https://www.npmjs.com/package/@babel/template/v/7.29.7) | 7.29.7 | MIT |
| [@babel/traverse](https://www.npmjs.com/package/@babel/traverse/v/7.29.16) | 7.29.16 | MIT |
| [@babel/types](https://www.npmjs.com/package/@babel/types/v/7.29.15) | 7.29.15 | MIT |
| [@esbuild/aix-ppc64](https://www.npmjs.com/package/@esbuild/aix-ppc64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/android-arm](https://www.npmjs.com/package/@esbuild/android-arm/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/android-arm64](https://www.npmjs.com/package/@esbuild/android-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/android-x64](https://www.npmjs.com/package/@esbuild/android-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/darwin-arm64](https://www.npmjs.com/package/@esbuild/darwin-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/darwin-x64](https://www.npmjs.com/package/@esbuild/darwin-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/freebsd-arm64](https://www.npmjs.com/package/@esbuild/freebsd-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/freebsd-x64](https://www.npmjs.com/package/@esbuild/freebsd-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-arm](https://www.npmjs.com/package/@esbuild/linux-arm/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-arm64](https://www.npmjs.com/package/@esbuild/linux-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-ia32](https://www.npmjs.com/package/@esbuild/linux-ia32/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-loong64](https://www.npmjs.com/package/@esbuild/linux-loong64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-mips64el](https://www.npmjs.com/package/@esbuild/linux-mips64el/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-ppc64](https://www.npmjs.com/package/@esbuild/linux-ppc64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-riscv64](https://www.npmjs.com/package/@esbuild/linux-riscv64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-s390x](https://www.npmjs.com/package/@esbuild/linux-s390x/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/linux-x64](https://www.npmjs.com/package/@esbuild/linux-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/netbsd-arm64](https://www.npmjs.com/package/@esbuild/netbsd-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/netbsd-x64](https://www.npmjs.com/package/@esbuild/netbsd-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/openbsd-arm64](https://www.npmjs.com/package/@esbuild/openbsd-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/openbsd-x64](https://www.npmjs.com/package/@esbuild/openbsd-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/openharmony-arm64](https://www.npmjs.com/package/@esbuild/openharmony-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/sunos-x64](https://www.npmjs.com/package/@esbuild/sunos-x64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/win32-arm64](https://www.npmjs.com/package/@esbuild/win32-arm64/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/win32-ia32](https://www.npmjs.com/package/@esbuild/win32-ia32/v/0.28.2) | 0.28.2 | MIT |
| [@esbuild/win32-x64](https://www.npmjs.com/package/@esbuild/win32-x64/v/0.28.2) | 0.28.2 | MIT |
| [@hookform/resolvers](https://www.npmjs.com/package/@hookform/resolvers/v/5.9.2) | 5.9.2 | MIT |
| [@jridgewell/gen-mapping](https://www.npmjs.com/package/@jridgewell/gen-mapping/v/0.3.13) | 0.3.13 | MIT |
| [@jridgewell/remapping](https://www.npmjs.com/package/@jridgewell/remapping/v/2.3.5) | 2.3.5 | MIT |
| [@jridgewell/resolve-uri](https://www.npmjs.com/package/@jridgewell/resolve-uri/v/3.1.3) | 3.1.3 | MIT |
| [@jridgewell/sourcemap-codec](https://www.npmjs.com/package/@jridgewell/sourcemap-codec/v/1.6.0) | 1.6.0 | MIT |
| [@jridgewell/trace-mapping](https://www.npmjs.com/package/@jridgewell/trace-mapping/v/0.3.31) | 0.3.31 | MIT |
| [@reduxjs/toolkit](https://www.npmjs.com/package/@reduxjs/toolkit/v/2.16.0) | 2.16.0 | MIT |
| [@rolldown/pluginutils](https://www.npmjs.com/package/@rolldown/pluginutils/v/1.0.0-rc.3) | 1.0.0-rc.3 | MIT |
| [@rollup/rollup-android-arm-eabi](https://www.npmjs.com/package/@rollup/rollup-android-arm-eabi/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-android-arm64](https://www.npmjs.com/package/@rollup/rollup-android-arm64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-android-x64](https://www.npmjs.com/package/@rollup/rollup-android-x64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-darwin-arm64](https://www.npmjs.com/package/@rollup/rollup-darwin-arm64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-darwin-x64](https://www.npmjs.com/package/@rollup/rollup-darwin-x64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-freebsd-arm64](https://www.npmjs.com/package/@rollup/rollup-freebsd-arm64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-freebsd-x64](https://www.npmjs.com/package/@rollup/rollup-freebsd-x64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-arm-gnueabihf](https://www.npmjs.com/package/@rollup/rollup-linux-arm-gnueabihf/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-arm-musleabihf](https://www.npmjs.com/package/@rollup/rollup-linux-arm-musleabihf/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-arm64-gnu](https://www.npmjs.com/package/@rollup/rollup-linux-arm64-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-arm64-musl](https://www.npmjs.com/package/@rollup/rollup-linux-arm64-musl/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-loong64-gnu](https://www.npmjs.com/package/@rollup/rollup-linux-loong64-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-loong64-musl](https://www.npmjs.com/package/@rollup/rollup-linux-loong64-musl/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-ppc64-gnu](https://www.npmjs.com/package/@rollup/rollup-linux-ppc64-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-ppc64-musl](https://www.npmjs.com/package/@rollup/rollup-linux-ppc64-musl/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-riscv64-gnu](https://www.npmjs.com/package/@rollup/rollup-linux-riscv64-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-riscv64-musl](https://www.npmjs.com/package/@rollup/rollup-linux-riscv64-musl/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-s390x-gnu](https://www.npmjs.com/package/@rollup/rollup-linux-s390x-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-x64-gnu](https://www.npmjs.com/package/@rollup/rollup-linux-x64-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-linux-x64-musl](https://www.npmjs.com/package/@rollup/rollup-linux-x64-musl/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-openbsd-x64](https://www.npmjs.com/package/@rollup/rollup-openbsd-x64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-openharmony-arm64](https://www.npmjs.com/package/@rollup/rollup-openharmony-arm64/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-win32-arm64-msvc](https://www.npmjs.com/package/@rollup/rollup-win32-arm64-msvc/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-win32-ia32-msvc](https://www.npmjs.com/package/@rollup/rollup-win32-ia32-msvc/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-win32-x64-gnu](https://www.npmjs.com/package/@rollup/rollup-win32-x64-gnu/v/4.69.2) | 4.69.2 | MIT |
| [@rollup/rollup-win32-x64-msvc](https://www.npmjs.com/package/@rollup/rollup-win32-x64-msvc/v/4.69.2) | 4.69.2 | MIT |
| [@standard-schema/spec](https://www.npmjs.com/package/@standard-schema/spec/v/1.1.0) | 1.1.0 | MIT |
| [@standard-schema/utils](https://www.npmjs.com/package/@standard-schema/utils/v/0.3.0) | 0.3.0 | MIT |
| [@tanstack/query-core](https://www.npmjs.com/package/@tanstack/query-core/v/5.108.4) | 5.108.4 | MIT |
| [@tanstack/react-query](https://www.npmjs.com/package/@tanstack/react-query/v/5.108.4) | 5.108.4 | MIT |
| [@types/babel__core](https://www.npmjs.com/package/@types/babel__core/v/7.20.5) | 7.20.5 | MIT |
| [@types/babel__generator](https://www.npmjs.com/package/@types/babel__generator/v/7.27.0) | 7.27.0 | MIT |
| [@types/babel__template](https://www.npmjs.com/package/@types/babel__template/v/7.4.4) | 7.4.4 | MIT |
| [@types/babel__traverse](https://www.npmjs.com/package/@types/babel__traverse/v/7.28.0) | 7.28.0 | MIT |
| [@types/d3-array](https://www.npmjs.com/package/@types/d3-array/v/3.2.2) | 3.2.2 | MIT |
| [@types/d3-color](https://www.npmjs.com/package/@types/d3-color/v/3.1.3) | 3.1.3 | MIT |
| [@types/d3-ease](https://www.npmjs.com/package/@types/d3-ease/v/3.0.2) | 3.0.2 | MIT |
| [@types/d3-interpolate](https://www.npmjs.com/package/@types/d3-interpolate/v/3.0.4) | 3.0.4 | MIT |
| [@types/d3-path](https://www.npmjs.com/package/@types/d3-path/v/3.1.1) | 3.1.1 | MIT |
| [@types/d3-scale](https://www.npmjs.com/package/@types/d3-scale/v/4.0.9) | 4.0.9 | MIT |
| [@types/d3-shape](https://www.npmjs.com/package/@types/d3-shape/v/3.2.0) | 3.2.0 | MIT |
| [@types/d3-time](https://www.npmjs.com/package/@types/d3-time/v/3.0.4) | 3.0.4 | MIT |
| [@types/d3-timer](https://www.npmjs.com/package/@types/d3-timer/v/3.0.2) | 3.0.2 | MIT |
| [@types/estree](https://www.npmjs.com/package/@types/estree/v/1.0.11) | 1.0.11 | MIT |
| [@types/react](https://www.npmjs.com/package/@types/react/v/19.3.3) | 19.3.3 | MIT |
| [@types/react-dom](https://www.npmjs.com/package/@types/react-dom/v/19.3.0) | 19.3.0 | MIT |
| [@types/use-sync-external-store](https://www.npmjs.com/package/@types/use-sync-external-store/v/0.0.6) | 0.0.6 | MIT |
| [@vitejs/plugin-react](https://www.npmjs.com/package/@vitejs/plugin-react/v/5.2.0) | 5.2.0 | MIT |
| [agent-base](https://www.npmjs.com/package/agent-base/v/6.0.2) | 6.0.2 | MIT |
| [asynckit](https://www.npmjs.com/package/asynckit/v/0.4.0) | 0.4.0 | MIT |
| [axios](https://www.npmjs.com/package/axios/v/1.21.1) | 1.21.1 | MIT |
| [baseline-browser-mapping](https://www.npmjs.com/package/baseline-browser-mapping/v/2.11.41) | 2.11.41 | Apache-2.0 |
| [browserslist](https://www.npmjs.com/package/browserslist/v/4.29.6) | 4.29.6 | MIT |
| [call-bind-apply-helpers](https://www.npmjs.com/package/call-bind-apply-helpers/v/1.0.2) | 1.0.2 | MIT |
| [caniuse-lite](https://www.npmjs.com/package/caniuse-lite/v/1.0.30001829) | 1.0.30001829 | CC-BY-4.0 |
| [combined-stream](https://www.npmjs.com/package/combined-stream/v/1.0.8) | 1.0.8 | MIT |
| [convert-source-map](https://www.npmjs.com/package/convert-source-map/v/2.0.0) | 2.0.0 | MIT |
| [cookie](https://www.npmjs.com/package/cookie/v/1.1.1) | 1.1.1 | MIT |
| [csstype](https://www.npmjs.com/package/csstype/v/3.2.4) | 3.2.4 | MIT |
| [d3-array](https://www.npmjs.com/package/d3-array/v/3.2.5) | 3.2.5 | ISC |
| [d3-color](https://www.npmjs.com/package/d3-color/v/3.1.1) | 3.1.1 | ISC |
| [d3-ease](https://www.npmjs.com/package/d3-ease/v/3.0.2) | 3.0.2 | BSD-3-Clause |
| [d3-format](https://www.npmjs.com/package/d3-format/v/3.1.3) | 3.1.3 | ISC |
| [d3-interpolate](https://www.npmjs.com/package/d3-interpolate/v/3.0.2) | 3.0.2 | ISC |
| [d3-path](https://www.npmjs.com/package/d3-path/v/3.1.1) | 3.1.1 | ISC |
| [d3-scale](https://www.npmjs.com/package/d3-scale/v/4.0.3) | 4.0.3 | ISC |
| [d3-shape](https://www.npmjs.com/package/d3-shape/v/3.2.1) | 3.2.1 | ISC |
| [d3-time](https://www.npmjs.com/package/d3-time/v/3.1.1) | 3.1.1 | ISC |
| [d3-time-format](https://www.npmjs.com/package/d3-time-format/v/4.1.1) | 4.1.1 | ISC |
| [d3-timer](https://www.npmjs.com/package/d3-timer/v/3.0.2) | 3.0.2 | ISC |
| [debug](https://www.npmjs.com/package/debug/v/4.4.3) | 4.4.3 | MIT |
| [decimal.js-light](https://www.npmjs.com/package/decimal.js-light/v/2.5.1) | 2.5.1 | MIT |
| [delayed-stream](https://www.npmjs.com/package/delayed-stream/v/1.0.0) | 1.0.0 | MIT |
| [dunder-proto](https://www.npmjs.com/package/dunder-proto/v/1.0.1) | 1.0.1 | MIT |
| [electron-to-chromium](https://www.npmjs.com/package/electron-to-chromium/v/1.5.496) | 1.5.496 | ISC |
| [es-define-property](https://www.npmjs.com/package/es-define-property/v/1.0.1) | 1.0.1 | MIT |
| [es-errors](https://www.npmjs.com/package/es-errors/v/1.3.0) | 1.3.0 | MIT |
| [es-object-atoms](https://www.npmjs.com/package/es-object-atoms/v/1.1.2) | 1.1.2 | MIT |
| [es-set-tostringtag](https://www.npmjs.com/package/es-set-tostringtag/v/2.1.0) | 2.1.0 | MIT |
| [es-toolkit](https://www.npmjs.com/package/es-toolkit/v/1.53.2) | 1.53.2 | MIT |
| [esbuild](https://www.npmjs.com/package/esbuild/v/0.28.2) | 0.28.2 | MIT |
| [escalade](https://www.npmjs.com/package/escalade/v/3.2.0) | 3.2.0 | MIT |
| [eventemitter3](https://www.npmjs.com/package/eventemitter3/v/5.0.4) | 5.0.4 | MIT |
| [fdir](https://www.npmjs.com/package/fdir/v/6.5.0) | 6.5.0 | MIT |
| [follow-redirects](https://www.npmjs.com/package/follow-redirects/v/1.16.3) | 1.16.3 | MIT |
| [form-data](https://www.npmjs.com/package/form-data/v/4.0.6) | 4.0.6 | MIT |
| [framer-motion](https://www.npmjs.com/package/framer-motion/v/12.43.0) | 12.43.0 | MIT |
| [fsevents](https://www.npmjs.com/package/fsevents/v/2.3.3) | 2.3.3 | MIT |
| [function-bind](https://www.npmjs.com/package/function-bind/v/1.1.2) | 1.1.2 | MIT |
| [gensync](https://www.npmjs.com/package/gensync/v/1.0.0-beta.2) | 1.0.0-beta.2 | MIT |
| [get-intrinsic](https://www.npmjs.com/package/get-intrinsic/v/1.3.0) | 1.3.0 | MIT |
| [get-proto](https://www.npmjs.com/package/get-proto/v/1.0.1) | 1.0.1 | MIT |
| [gopd](https://www.npmjs.com/package/gopd/v/1.2.0) | 1.2.0 | MIT |
| [has-symbols](https://www.npmjs.com/package/has-symbols/v/1.1.0) | 1.1.0 | MIT |
| [has-tostringtag](https://www.npmjs.com/package/has-tostringtag/v/1.0.2) | 1.0.2 | MIT |
| [hasown](https://www.npmjs.com/package/hasown/v/2.0.4) | 2.0.4 | MIT |
| [https-proxy-agent](https://www.npmjs.com/package/https-proxy-agent/v/5.0.1) | 5.0.1 | MIT |
| [immer](https://www.npmjs.com/package/immer/v/11.2.14) | 11.2.14 | MIT |
| [internmap](https://www.npmjs.com/package/internmap/v/2.0.3) | 2.0.3 | ISC |
| [js-tokens](https://www.npmjs.com/package/js-tokens/v/4.0.0) | 4.0.0 | MIT |
| [jsesc](https://www.npmjs.com/package/jsesc/v/3.1.0) | 3.1.0 | MIT |
| [json5](https://www.npmjs.com/package/json5/v/2.2.3) | 2.2.3 | MIT |
| [lru-cache](https://www.npmjs.com/package/lru-cache/v/5.1.1) | 5.1.1 | ISC |
| [lucide-react](https://www.npmjs.com/package/lucide-react/v/0.468.0) | 0.468.0 | ISC |
| [math-intrinsics](https://www.npmjs.com/package/math-intrinsics/v/1.1.0) | 1.1.0 | MIT |
| [mime-db](https://www.npmjs.com/package/mime-db/v/1.52.0) | 1.52.0 | MIT |
| [mime-types](https://www.npmjs.com/package/mime-types/v/2.1.35) | 2.1.35 | MIT |
| [motion-dom](https://www.npmjs.com/package/motion-dom/v/12.43.0) | 12.43.0 | MIT |
| [motion-utils](https://www.npmjs.com/package/motion-utils/v/12.39.0) | 12.39.0 | MIT |
| [ms](https://www.npmjs.com/package/ms/v/2.1.3) | 2.1.3 | MIT |
| [nanoid](https://www.npmjs.com/package/nanoid/v/3.3.20) | 3.3.20 | MIT |
| [node-releases](https://www.npmjs.com/package/node-releases/v/2.0.66) | 2.0.66 | MIT |
| [picocolors](https://www.npmjs.com/package/picocolors/v/1.1.1) | 1.1.1 | ISC |
| [picomatch](https://www.npmjs.com/package/picomatch/v/4.0.7) | 4.0.7 | MIT |
| [postcss](https://www.npmjs.com/package/postcss/v/8.5.34) | 8.5.34 | MIT |
| [proxy-from-env](https://www.npmjs.com/package/proxy-from-env/v/2.1.0) | 2.1.0 | MIT |
| [react](https://www.npmjs.com/package/react/v/19.3.1) | 19.3.1 | MIT |
| [react-dom](https://www.npmjs.com/package/react-dom/v/19.3.1) | 19.3.1 | MIT |
| [react-hook-form](https://www.npmjs.com/package/react-hook-form/v/7.92.0) | 7.92.0 | MIT |
| [react-is](https://www.npmjs.com/package/react-is/v/19.3.1) | 19.3.1 | MIT |
| [react-redux](https://www.npmjs.com/package/react-redux/v/9.3.1) | 9.3.1 | MIT |
| [react-refresh](https://www.npmjs.com/package/react-refresh/v/0.18.0) | 0.18.0 | MIT |
| [react-router](https://www.npmjs.com/package/react-router/v/7.18.7) | 7.18.7 | MIT |
| [react-router-dom](https://www.npmjs.com/package/react-router-dom/v/7.18.7) | 7.18.7 | MIT |
| [recharts](https://www.npmjs.com/package/recharts/v/3.11.3) | 3.11.3 | MIT |
| [redux](https://www.npmjs.com/package/redux/v/5.0.1) | 5.0.1 | MIT |
| [redux-thunk](https://www.npmjs.com/package/redux-thunk/v/3.1.0) | 3.1.0 | MIT |
| [reselect](https://www.npmjs.com/package/reselect/v/5.2.0) | 5.2.0 | MIT |
| [rollup](https://www.npmjs.com/package/rollup/v/4.69.2) | 4.69.2 | MIT |
| [scheduler](https://www.npmjs.com/package/scheduler/v/0.28.0) | 0.28.0 | MIT |
| [semver](https://www.npmjs.com/package/semver/v/6.3.2) | 6.3.2 | ISC |
| [set-cookie-parser](https://www.npmjs.com/package/set-cookie-parser/v/2.7.3) | 2.7.3 | MIT |
| [source-map-js](https://www.npmjs.com/package/source-map-js/v/1.3.0) | 1.3.0 | BSD-3-Clause |
| [tiny-invariant](https://www.npmjs.com/package/tiny-invariant/v/1.3.3) | 1.3.3 | MIT |
| [tinyglobby](https://www.npmjs.com/package/tinyglobby/v/0.2.17) | 0.2.17 | MIT |
| [tslib](https://www.npmjs.com/package/tslib/v/2.9.1) | 2.9.1 | 0BSD |
| [typescript](https://www.npmjs.com/package/typescript/v/5.9.3) | 5.9.3 | Apache-2.0 |
| [update-browserslist-db](https://www.npmjs.com/package/update-browserslist-db/v/1.4.0) | 1.4.0 | MIT |
| [use-sync-external-store](https://www.npmjs.com/package/use-sync-external-store/v/1.7.0) | 1.7.0 | MIT |
| [victory-vendor](https://www.npmjs.com/package/victory-vendor/v/38.1.1) | 38.1.1 | MIT AND ISC AND BSD-3-Clause |
| [vite](https://www.npmjs.com/package/vite/v/7.3.8) | 7.3.8 | MIT |
| [yallist](https://www.npmjs.com/package/yallist/v/3.1.1) | 3.1.1 | ISC |
| [zod](https://www.npmjs.com/package/zod/v/4.6.7) | 4.6.7 | MIT |

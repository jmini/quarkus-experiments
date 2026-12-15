# quarkus-with-grpc-multimodule

This project uses Quarkus.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./gradlew app:quarkusDev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./gradlew build
```

It produces the `quarkus-run.jar` file in the `build/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `build/quarkus-app/lib/` directory.

The application is now runnable using `java -jar build/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./gradlew app:build -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar build/*-runner.jar`.

## Test the GRPC service:

List all the grpc services using the reflection:

```
grpcurl -plaintext localhost:9000 list
```

Call the "SayHello" service with `grpcurl`

```
grpcurl -plaintext -d '{ "name": "alice" }'  localhost:9000 hello.HelloGrpc/SayHello     
```

## Use the java client:

Via gradle:

```
./gradlew client:run
```

## Module setup:

The `.proto` files live in one module that compiles nothing, and each kind of generated code has its own thin module that consumes them.
Each consumer picks the flavour it needs: the client stays free of Quarkus, the application gets the Quarkus classes.

* `:model`: contains the `*.proto` file in `src/main/proto` and produces a `jar` containing only the `*.proto` files (exposed to the other modules through the `protoCfg` configuration).
* `:model-java`
    - uses the `:model` jar to access the `*.proto` files
    - generates the plain grpc-java code, with no Quarkus dependency.
* `:model-quarkus`
    - uses the `:model` jar, like `:model-java`
    - generates the grpc-java code plus the Quarkus Mutiny stubs, post-processed by `GrpcPostProcessing`, and contains a `beans.xml`.
    - same Java package as `:model-java`: an application uses one flavour, never both.
* `:model-doc`
    - uses the `:model` jar, like `:model-java`
    - generates the documentation written in the `.proto` comments with [protoc-gen-doc](https://github.com/pseudomuto/protoc-gen-doc), instead of code:
      - `jar` containing only `model-doc.json`, for code that reads the documentation, for example with [protodoc4j](https://github.com/unblu/protodoc4j) (`com.unblu.protodoc4j:protodoc4j` on Maven Central), the Java model of protoc-gen-doc's JSON;
      - `build/proto-reference/proto-reference.md`, a human-readable reference (`./gradlew model-doc:protoReference`).
* `:app`: quarkus application, uses `:model-quarkus`
* `:client`: java application, uses `:model-java`

The build logic is in `buildSrc/`:

* `buildlogic.protoc-conventions`: protoc, the grpc plugin and the protobuf/grpc runtime dependencies, for every flavour. `protocVersion` and `grpcVersion` in `gradle.properties` are the versions of `protoc` and `protoc-gen-grpc-java` that the Quarkus BOM manages: bump them with `quarkusPlatformVersion`.
* `buildlogic.protoc-java-conventions` and `buildlogic.protoc-quarkus-conventions`: the plain and the Quarkus flavour.
* `buildlogic.quarkus-versions`: the Quarkus BOM picks the versions inside this build, but it is not published. A plain consumer of `model-java` (like `client`) gets no Quarkus BOM constraints on its classpath. Check it with `./gradlew publishToMavenLocal`: the published `model-java` POM and module metadata do not mention `quarkus-bom`.

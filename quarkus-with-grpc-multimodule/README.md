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

* `:model`: contains the `*.proto` file in `src/main/proto` and produces:
    - `jar` containing the grpc java code derived from the proto file.
    - `jar` with the `proto` classifier, containing only the `*.proto` files.
* `:model-quarkus`
    - uses the `:model` jar with `proto` classifier to access the same `*.proto` sources file
    - create a grpc java specialised for quarkus code.
* `:model-doc`
    - uses the `:model` jar with `proto` classifier, like `:model-quarkus`
    - generates the documentation written in the `.proto` comments with [protoc-gen-doc](https://github.com/pseudomuto/protoc-gen-doc), instead of code:
      - `jar` containing only `model-doc.json`, for code that reads the documentation, for example with [protodoc4j](https://github.com/unblu/protodoc4j) (`com.unblu.protodoc4j:protodoc4j` on Maven Central), the Java model of protoc-gen-doc's JSON;
      - `build/proto-reference/proto-reference.md`, a human-readable reference (`./gradlew model-doc:protoReference`).
* `:app`: quarkus application, uses `:model-quarkus`
* `:client`: java application, uses `:model`

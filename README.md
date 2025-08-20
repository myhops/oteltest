# Learnings of Java Otel Instrumentation

* Zero code instrumentation with agent
* Configure logging with trace id and span id
* Add packages for instrumentation
* Test with otel collector


## Test appplication

The test application is a simple rest server that serves these GET urls on port 8080:

* /: returns Hello
* /getdown: performs a get on /downstream
* /downstream: returns "hello from down under"

The best test is to curl on localhost:8080/getdown, because this should generate spans for both /downstream and /getdown, and the spans for /getdown will have the parent set.

Compile and run the app with `./scripts/run.sh`

## Test setup

To perform the test, you need to have an otel collector running, that the instrumented app can send the signals to. 

Start the otel collector with `./scripts/otelcol/run-collector.sh`

## Add spans with annotations

You can add spans with annotations or with code. 
The first approach is easier, but does not allow you to e.g. add events to a span. 
You need to add Java code for that.

This snippet shows how to add a span and span attributes using annotations.

```java
    ...
    @WithSpan() // Span name will be the name of the method.
    public void doSomething(@SpanAttribute String something) {
        ...
    }

    // Give the span and the parameter a different name and the span kind.
    @WithSpan("different span name", kind = SpanKind.SERVER)
    public void doSomethingElse(@SpanAttribute("different attribute name") String something) {
        ...
    }
    ...
```

## Use span to add events with code

The annotations do not allow us to add events to the span. 
Adding it is not that hard when we combine it with the @WithSpan annotation. 
All you need is to get the current span.

```java
    ...
    var span = Span.current();
    // add an event
    span.addEvent("I did it");
    ...
```

## Enable open telemetry logging

Adding loggin with trace id and span id correlation can be easily performed by adding a log4j2.xml file in resources that adds an open telemetry logger.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="INFO" packages="io.opentelemetry.instrumentation.log4j.appender.v2_17">
    <!-- [OTEL] -->
    <Appenders>
        <OpenTelemetry name="OpenTelemetryAppender"/>
    </Appenders>
    <Loggers>
        <Root>
            <AppenderRef ref="OpenTelemetryAppender" level="All"/>
        </Root>
    </Loggers>
</Configuration>
```

## Metrics

To add metrics, you need to have access to a meter provider. 
The GlobalOpenTelemetry class gives access to the OpenTelemetry that the agent configured for us.


FROM azul/zulu-openjdk-alpine:25-latest

RUN apk add --no-cache python3 py3-pip

RUN pip install --no-cache-dir --break-system-packages pycryptodome requests colorama
RUN pip install --no-cache-dir --break-system-packages --no-deps tinytuya

WORKDIR /app
COPY build/libs/app.jar app.jar

ENV LISTEN_HOST=0.0.0.0
ENV LISTEN_PORT=8080
ENV LOG_LEVEL=INFO
ENV DEVICE_CONFIG=devices.properties
ENV DEVICE_DRIVER=tinytuya

EXPOSE 8080

ENTRYPOINT ["java", "-server", "-XX:+UseContainerSupport", "-XX:MinRAMPercentage=50.0", "-XX:MaxRAMPercentage=80.0", "-server", "-jar", "app.jar"]
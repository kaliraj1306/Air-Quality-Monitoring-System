
#include "MQ135.h"

#define MQ135_PIN A0

MQ135 gasSensor(MQ135_PIN);

unsigned long previousMillis = 0;
const unsigned long interval = 1000;

void setup() {
    Serial.begin(9600);
    pinMode(MQ135_PIN, INPUT);

    // Short startup pause only; this is not full sensor warm-up.
    delay(2000);
}

void loop() {

    unsigned long currentMillis = millis();

    if (currentMillis - previousMillis >= interval) {

        previousMillis = currentMillis;

        int rawValue = analogRead(MQ135_PIN);

        // Estimated value from the MQ135 library.
        float estimatedPPM = gasSensor.getPPM();

        // Format required by Java SerialManager:
        // rawValue,estimatedPPM
        Serial.print(rawValue);
        Serial.print(",");
        Serial.println(estimatedPPM, 2);
    }
}

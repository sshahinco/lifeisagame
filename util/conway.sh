#!/usr/bin/env bash
# Conway's Game of Life — project commands
# Usage: source conway.sh

CONWAY_DIR="$PWD"

conwaySetup() {
    # Install SDKMAN if not present
    if ! command -v sdk &>/dev/null; then
        curl -s "https://get.sdkman.io" | bash
        source "$HOME/.sdkman/bin/sdkman-init.sh"
    fi
    sdk install java 25.0.2-amzn
    brew install maven
}

conwayPlay() {
    if ! command -v java &>/dev/null || ! command -v mvn &>/dev/null; then
        conwaySetup
    fi
    mvn -f "$CONWAY_DIR/pom.xml" package -DskipTests -q \
        && java -jar "$CONWAY_DIR/target/conway.jar"
}

conwayTest() {
    mvn -f "$CONWAY_DIR/pom.xml" test
}

conwayBenchmark() {
    mvn -f "$CONWAY_DIR/pom.xml" verify -P benchmark -DskipTests
}

conwayBenchmarkSave() {
    mvn -f "$CONWAY_DIR/pom.xml" verify -P benchmark -DskipTests \
        && python3 "$CONWAY_DIR/util/benchmark-md-converter.py"
}

JAVA  ?= java
JAVAC ?= javac
FLAGS ?= --release 17 -Xlint:all
SRC   := $(shell find src -name '*.java')
TEST  := $(shell find test -name '*.java')

.PHONY: build run test clean

build:
	mkdir -p bin
	$(JAVAC) $(FLAGS) -d bin $(SRC)

run: build
	$(JAVA) -cp bin App

test: build
	mkdir -p bin-test
	$(JAVAC) $(FLAGS) -cp bin -d bin-test $(TEST)
	$(JAVA) -cp bin:bin-test FrameworkTest

clean:
	rm -rf bin bin-test

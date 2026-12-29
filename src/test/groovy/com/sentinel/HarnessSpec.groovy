package com.sentinel

import spock.lang.Specification

class HarnessSpec extends Specification {

    def "the test harness runs"() {
        expect:
        1 + 1 == 2
    }
}

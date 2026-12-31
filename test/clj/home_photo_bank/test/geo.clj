(ns home-photo-bank.test.geo
  (:require [clojure.test :refer :all]
            [ring.mock.request :refer :all]
            [clojure.string :as s]
            [clojure.tools.logging :as log]
            
            [home-photo-bank.routes.home :refer :all]
            [home-photo-bank.test.utils :as tu]
            ))

(use-fixtures :once tu/use-test-env)

(deftest test-test
  (testing "just a test"
    (let [a 1]
      (is (= a 1)))))

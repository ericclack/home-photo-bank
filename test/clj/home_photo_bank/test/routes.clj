(ns home-photo-bank.test.routes
  (:require [clojure.test :refer :all]
            [ring.mock.request :refer :all]
            [clojure.string :as s]
            [clojure.tools.logging :as log]
            
            [home-photo-bank.routes.home :refer :all]
            [home-photo-bank.test.utils :as tu]
            ))

(use-fixtures :once tu/use-test-env)

(deftest test-home-route
  (testing "home page route"
    (let [response (home-page)]
      (is (s/includes? response "2015"))
      (is (s/includes? response "2025")))))

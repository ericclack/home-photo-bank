(ns home-photo-bank.test.geo
  (:require [clojure.test :refer :all]
            [ring.mock.request :refer :all]
            [clojure.string :as s]
            [clojure.tools.logging :as log]
            
            [home-photo-bank.photo-store :as ps]
            [home-photo-bank.test.utils :as tu]
            ))

(use-fixtures :once tu/use-test-env)

(deftest test-metadata-includes-gps
  (testing "Metadata generated from photo should include GPS"
    (let [file (ps/media-path "_test" "sunset.jpeg")
          metadata (ps/make-photo-metadata file)
          [lat, long] (metadata :location)]
      (println lat long)
      (is (some? lat))
      (is (some? long))
      (is (<= 51.175 lat 51.176))
      (is (<= -4.214 long -4.213))

      )))

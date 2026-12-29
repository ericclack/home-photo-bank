(ns home-photo-bank.test.utils
  (:require [clojure.test :refer :all]
            [environ.core :refer [env]]
            [clojure.string :as s]
            [clojure.tools.logging :as log]
             [monger.core :as mg]
            
            [home-photo-bank.utils :as u]
            [home-photo-bank.photo-store :as ps]
            [home-photo-bank.models.db :as db]))

(defn create-fixture
  []
  (let [filename "sky.jpeg"
        photo1-path "media-test/_test/sky.jpeg"
        test-photo1 (db/photo-metadata photo1-path)]
    (if-not test-photo1
      (db/set-photo-metadata!
       {:_id photo1-path
        :path photo1-path
        :filename filename
        :name filename
        :datetime nil
        :category "2015/1/1"
        :keywords (ps/file-name-to-keywords photo1-path)
        })
      
      )))


(defn use-test-env
  "Use the test database instance
  and TODO: ensure we have some test data"
  [f]
  
  (with-redefs [db/database-url (env :database-test-url)
                db/db (:db (mg/connect-via-uri (env :database-test-url)))
                ps/the-media-path (env :media-test-path)]
    (log/debug "Using test environment: file system and database")
    
      (create-fixture)
      (f)
    ))

;; -----------------------------------------------------------

(deftest parent-category
  (testing "parent from y/m/d category"
    (is (= "2019/09" (u/parent-category "2019/09/30")))
    (is (= "1972/12" (u/parent-category "1972/12/06")))
    (is (= "1980" (u/parent-category "1980/01")))
    (is (= "" (u/parent-category "1980")))
    ))

(deftest search-words-from-url
  (testing "get search word from URL containing from=..."
    (is (= ["apple" "banana"] (u/search-words-from-photo-url "http://0.0.0.0:3000/photo/_next/media/2012/6/16/spain-icecream-1.jpg?from=/photos/_search?word=apple%20banana")))
    (is (= [] (u/search-words-from-photo-url "")))
    (is (= [] (u/search-words-from-photo-url "http://0.0.0.0:3000/photo/_next/media/2012/6/16/spain-icecream-1.jpg?from=/photos/_search?words=apple%20banana")))
  ))

(deftest dms->coord
  (testing "deg minutes seconds N/S/E/W tests"
    (is (= 0.0 (u/dms->coord 0 0 0 "N")))
    (is (= 50.5 (u/dms->coord 50 30 0 "E")))
    (is (= -50.25 (u/dms->coord 50 15 0 "S")))
    (is (= (float -50.76) (u/dms->coord 50 45 36 "W")))
    ;; Some GPS data has neg degrees and S or W!
    (is (= -50.5 (u/dms->coord -50 30 0 "W")))
    ))

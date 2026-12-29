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
  (let [photos-path "media-test/_test"
        sky-photo "sky.jpeg"
        sunset-photo "sunset.jpeg"
        flower-photo "flower_exif2.jpg"
        
        test-photo-sky    (db/photo-metadata (str photos-path "/" sky-photo))
        test-photo-sunset (db/photo-metadata (str photos-path "/" sunset-photo))
        test-photo-flower (db/photo-metadata (str photos-path "/" flower-photo))]

    
    (if-not test-photo-sky
      (db/set-photo-metadata!
       {:_id (str photos-path "/" sky-photo)
        :path (str photos-path "/" sky-photo)
        :filename sky-photo
        :name sky-photo
        :datetime nil
        :category "2015/1/1"
        :keywords '["sky" "cloud" "blue" "hill"]
        :notes "Some notes about this photo of the sky"
        }))
    (if-not test-photo-sunset
      (db/set-photo-metadata!
       {:_id (str photos-path "/" sunset-photo)
        :path (str photos-path "/" sunset-photo)
        :filename sunset-photo
        :name sunset-photo
        :datetime nil
        :category "2015/2/1"
        :keywords '["sunset" "beach" "wave" "hill"]
        }))
    (if-not test-photo-flower
      (db/set-photo-metadata!
       {:_id (str photos-path "/" flower-photo)
        :path (str photos-path "/" flower-photo)
        :filename flower-photo
        :name flower-photo
        :datetime nil
        :category "2015/3/1"
        :keywords '["flower" "petal" "green"]
        }))    
      
      ))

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

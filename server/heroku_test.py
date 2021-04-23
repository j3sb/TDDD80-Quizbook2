import requests
import random

URL = "http://localhost:5000/"#"https://labbook3.herokuapp.com/"

basicTest = requests.get(URL)
print(basicTest.text)

USERNAME = "algot_360_ez"
PASSWORD = "123togla123"


# create user
createUser = requests.post(URL + "create_user", data = {
            "username": "" + USERNAME, # str(random.randint(0, 999999)),
            "password": PASSWORD
        })
print("created user", createUser.text)

# login
loginUser = requests.post(URL + "user/login",
    data = {
        "username": USERNAME,
        "password": PASSWORD
    })
authToken = (loginUser.json())["token"]

print(loginUser.text)

create_quiz = requests.post(URL + "create_quiz",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	}
)

print(create_quiz.text)

logoutUser = requests.post(URL + "user/logout",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})

print(logoutUser.text)

#test 404
four04Test = requests.get(URL + "/69420")
print(four04Test.status_code)#404

#test 405
five05 = requests.put(URL + "/login")
print(five05.status_code)#405

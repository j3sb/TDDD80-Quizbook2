import requests
import json
import random

URL = "http://127.0.0.1:5000/"#"https://labbook3.herokuapp.com/"

basicTest = requests.get(URL)
print(basicTest.text)

USERNAME = "algot_360_ez"
PASSWORD = "123togla123"

google = requests.get("https://www.google.com")
print(google.text)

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

quiz = {
		"title": "ez noobs",
		"quiz": [
			{
				"question": "1+1 = ",
				"answers": [
					{
					"answer": "1",
					"isTrue": False
					},
					{
					"answer": "2",
					"isTrue": True
					},
					{
					"answer": "69",
					"isTrue": True
					},
					{
					"answer": "420",
					"isTrue": True
					}					
				],
				"type": "multianswer"
			},
			{
				"question": "420+69 = ",
				"answers": [
					{
					"answer": "1",
					"isTrue": False
					},
					{
					"answer": "69",
					"isTrue": True
					},
					{
					"answer": "420",
					"isTrue": False
					}					
				],
				"type": "singleanswer"
			}
		]
	}

print(quiz)

create_quiz = requests.post(URL + "create_quiz",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	},
	json = quiz
)

print(create_quiz.text)

get_quizzes = requests.get(URL + f"get_quizzes/{USERNAME}")

print(get_quizzes.text)

quizzes = get_quizzes.json()["quizzes"]

for index, quiz in enumerate(quizzes):
	if(index > 30):
		break
	get_quiz = requests.get(URL + "get_quiz/" + str(quiz["id"]))
	print(get_quiz.text)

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

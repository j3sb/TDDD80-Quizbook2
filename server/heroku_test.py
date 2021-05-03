import requests
import json
import random

URL = "http://127.0.0.1:5000/"#"https://labbook3.herokuapp.com/"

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
login_user = requests.post(URL + "user/login",
    data = {
        "username": USERNAME,
        "password": PASSWORD
    })
authToken = (login_user.json())["token"]

print(login_user.text)

# get self
"""
get_self = requests.get(URL + "get_self",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	} 
)
uID = get_self.json()["id"]
"""
uID = 1
print("uID", uID)


# create quiz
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

create_quiz = requests.post(URL + "create_quiz",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	},
	json = quiz
)

print(create_quiz.text)

# get quizzes
get_quizzes = requests.get(URL + f"get_quizzes/{uID}")

print(get_quizzes.ok)

quizzes = get_quizzes.json()["quizzes"]

# get quiz, like, dislike
for index, quiz in enumerate(quizzes):
	if(index > 30):
		break
	get_quiz = requests.get(URL + "get_quiz/" + str(quiz["id"]))
	print(get_quiz.ok)

	post_comment = requests.post(URL + "post_comment/" + str(get_quiz.json()["id"]) + "/this quiz has index: " +  str(get_quiz.json()["id"]),
		headers = {
			"Authorization": f"Bearer {authToken}" 
		})
	print(post_comment.text)

	like = requests.post(URL + "like/" + str(get_quiz.json()["id"]),
		headers = {
			"Authorization": f"Bearer {authToken}" 
		})
	print(like.text)

	dislike = requests.post(URL + "dislike/" + str(get_quiz.json()["id"]),
		headers = {
			"Authorization": f"Bearer {authToken}" 
		})
	print(dislike.text)

# get user
get_user = requests.get(URL + f"get_user/{uID}")
print(get_user.ok)

FRIENDNAME = USERNAME + " friend (: " + str(random.randint(0, 999999))
# create friend/follow
create_friend = requests.post(URL + "create_user", data = {
            "username": FRIENDNAME,
            "password": PASSWORD
        })
print("created friend", create_friend.text)
fID = create_friend.json()["id"]

# add friend
add_friend = requests.post(URL + f"add_friend/{fID}",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})
print(add_friend.text)

# add follow
add_follow = requests.post(URL + f"add_follow/{fID}",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})
print(add_follow.text)

# login as friend
login_friend = requests.post(URL + "user/login",
    data = {
        "username": FRIENDNAME,
        "password": PASSWORD
    })
friendAuthToken = (login_friend.json())["token"]

print(login_friend.text)

# get friend requests
friend_self = requests.get(URL + "get_self",
	headers = {
		"Authorization": f"Bearer {friendAuthToken}" 
	})
friend_requests = friend_self.json()["friend requests"]
print(friend_requests)

# accept friend requests
for request in friend_requests:
	accept_friend = requests.post(URL + "add_friend/" + str(request),
	headers = {
		"Authorization": f"Bearer {friendAuthToken}" 
	})
	print(accept_friend.text)

# get friends
friends = requests.get(URL + "get_friends",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})
print(friends.text)

# remove friends
friends_list = friends.json()["friends"]
for friend in friends_list:
	remove_friend = requests.post(URL + "/remove_friend/" + str(friend["id"]),
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})
	
	print(remove_friend.text)

# get follows
follows = requests.get(URL + "get_follows",
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})
print(follows.text)

# remove follow
follows_list = follows.json()["follows"]
for follow in follows_list:
	remove_follow = requests.post(URL + "/remove_follow/" + str(follow["id"]),
	headers = {
		"Authorization": f"Bearer {authToken}" 
	})
	
	print(remove_follow.text)

# logout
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

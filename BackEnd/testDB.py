import tempfile
import os
import pytest
import server as server
import requests
import json
import time

url = "http://127.0.0.1:5000"

response = requests.get(url)
data = response.text


@pytest.fixture()
def app():
    db_fd, name= tempfile.mkstemp()
    server.server.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///'+str(name)
    server.server.config['TESTING'] = True
    with server.server.test_client() as client:
        with server.server.app_context():
            server.db.create_all()
        yield client
    os.close(db_fd)
    os.unlink(name)


@pytest.fixture()
def client(app):
    return server.server.test_client()

@pytest.fixture()
def runner(app):
    return app.test_cli_runner()

#----------------------Clearing (reseting) the DB before the tests ----------------------#


# def test_reset(client):
#     #Reset database before tests
#     client.get("/reset")

    
#---------------------- Test User creation and login ----------------------#
def testuser_creation_and_login(client):
    user1_data = {
    'username': 'Lukas',
    'password': '1234'
    }
    user2_data = {
    'username': 'Arthur',
    'password': 'abcdef'
    }
    user3_data = {
    'username': 'Totaly_not_Arthur2',
    'password': 'abcdef'
    }
    user1 = client.post('/user/register', json = user1_data)
    user2 = client.post('/user/register', json = user2_data)
    #Check creating 2 of the same users
    user3 = client.post('/user/register', json = user2_data)

#     assert 200 == user1.status_code
#     assert 200 == user2.status_code
#     assert 400 == user3.status_code

    #Creating user3 <|(:3)-<-o-<
    real_user3 = client.post('/user/register', json = user3_data)
    assert 200 == real_user3.status_code

    #User login tests
    login_data1 = {
    'username': 'Lukas',
    'password': '1234'
    }
    login_data2 = {
    'username': 'Arthur',
    'password': 'abcdef'
    }
    #Login to users
    login_user1 = client.post("/user/login", json = login_data1)
    login_user2 = client.post("/user/login", json = login_data2)
    
    #Log in to the same user twice
    login_user3 = client.post("/user/login", json = login_data2)

#     assert 200 == login_user1.status_code
#     assert 200 == login_user2.status_code
#     #Login 2 times with same user (should work?)
#     assert 200 == login_user3.status_code

    #Login with wrong password and to user that doesn't exist
    faulty_login_data = {
        'username': 'Arthur',
        'password': 'wrong password :)'
    }
    not_existing_user_login_data = {
    'username': 'I do not exist',
    'password': ''
    }
    faulty_login = client.post("/user/login", json = faulty_login_data)
    non_existing_user_login = client.post("/user/login", json = not_existing_user_login_data)

    assert 400 == faulty_login.status_code
    assert 400 == non_existing_user_login.status_code


#----------------------Test logout Stuff----------------------#

# def test_logout(client):
#     #Login user1
#     login_data = {
#     'username': 'Lukas',
#     'password': '1234'
#     }
#     user1 = client.post("/user/login", json = login_data)
#     assert 200 == user1.status_code
#     valid_token1 = json.loads(user1.text)['token']
#     #Logout test
#     logout = client.post("/user/logout", headers = {'Authorization' : 'Bearer ' + valid_token1}) #valid_token2 is now invalid
#     assert 200 == logout.status_code

# #----------------------Test Posting Stuff----------------------#

def test_post(client):
    """Method for testing posting pictures"""
    #Create two valid and one invalid token
    login_data = {
    'username': 'Lukas',
    'password': '1234'
    }
    user1 = client.post("/user/login", json = login_data)
    assert 200 == user1.status_code
    valid_token1 = json.loads(user1.text)['token']
    login_data2 = {
    'username': 'Arthur',
    'password': 'abcdef'
    }
    user2 = client.post("/user/login", json = login_data2)
    assert 200 == user2.status_code
    valid_token2 = json.loads(user2.text)['token']
    
    post_data1 = {
    'posted_by': 'Lukas',
    'picture': 'okok123',
    'caption': 'monkey',
    'location' : 'vv3'
    }
    post_data2 = {
    'posted_by': 'Arthur',
    'picture': 'sauna_picture',
    'caption': ':3',
    'location' : 'C huset'
    }
    #Should not work! No user with that name!
    post_data3 = {
    'posted_by': 'No one',
    'picture': 'big picture',
    'caption': '----',
    'location' : 'Space'
    }
    #Test multiple post from same user
    post_data4 = {
        'posted_by' : 'Lukas',
        'picture' : 'on top of big mountain',
        'caption' : 'chilling',
        'location' : 'vallamassivet'
    }
    #Two normal posts
    post1 = client.post("/post/image", json = post_data1, headers = {'Authorization' : 'Bearer ' + valid_token1})
    post2 = client.post("/post/image", json = post_data2, headers = {'Authorization' : 'Bearer ' + valid_token2})
    #Post from a user that doesn't exist
    post3 = client.post("/post/image", json = post_data3, headers = {'Authorization' : 'Bearer ' + valid_token2})
    #Multiple posts from the same user
    post4 = client.post("/post/image", json = post_data4, headers = {'Authorization' : 'Bearer ' + valid_token1})

#     assert 200 == post1.status_code #Test normal post with first user
#     assert 200 == post2.status_code #Test normal post with second user
#     assert 400 == post3.status_code #User doesn't exist
#     assert 200 == post4.status_code #Test that two posts with the same user works!

#     #Logout with second user
#     client.post("/user/logout", headers = {'Authorization' : 'Bearer ' + valid_token2}) #valid_token2 is now invalid
#     post5 = client.post("/post/image", json = post_data2, headers = {'Authorization' : 'Bearer ' + valid_token2})
#     assert 401 == post5.status_code #Check that logged out user shouldn't be able to post


# #----------------------Test Comments Stuff----------------------#


def test_comment(client):
    """A method to test posting comments"""
    #Create a valid token
    login_data = {
    'username': 'Arthur',
    'password': 'abcdef'
    }
    user1 = client.post("/user/login", json = login_data)
    assert 200 == user1.status_code
    valid_token1 = json.loads(user1.text)['token']

    #Test comments on post that exists
    comment_data1 = {
        'post_id' : 1,
        'comment' : 'Vacker lök',
        'user_id' : 3
    }
    comment_data2 = {
        'post_id' : 1,
        'comment' : 'tomater pls',
        'user_id' : 2
    }
    comment1 = client.post("/post/comment", json = comment_data1, headers = {'Authorization' : 'Bearer ' + valid_token1})    
    comment2 = client.post("/post/comment", json = comment_data2, headers = {'Authorization' : 'Bearer ' + valid_token1})    

    #Check if comments can be made
    assert 200 == comment1.status_code
    assert 200 == comment2.status_code #Check if multiple comments can be made on same post from same user

# #----------------------Test like Stuff----------------------#

# def test_likes(client):
#     #Create a valid token
#     login_data = {
#     'username': 'Lukas',
#     'password': '1234'
#     }
#     user1 = client.post("/user/login", json = login_data)
#     assert 200 == user1.status_code
#     valid_token1 = json.loads(user1.text)['token']
#     login_data2 = {
#     'username': 'Arthur',
#     'password': 'abcdef'
#     }
#     user2 = client.post("/user/login", json = login_data2)
#     assert 200 == user2.status_code
#     valid_token2 = json.loads(user2.text)['token']
#     #Test liking the post
#     like1 = client.post("/post/1/like/1", headers = {'Authorization' : 'Bearer ' + valid_token1})    
#     assert 200 == like1.status_code

#     #Test for another user liking the same post
#     like2 = client.post("/post/1/like/2", headers = {'Authorization' : 'Bearer ' + valid_token2})    
#     assert 200 == like2.status_code

#     #Test unliking (is done by liking the same post twice)
#     unlike1 = client.post("/post/1/like/1", headers = {'Authorization' : 'Bearer ' + valid_token1})    
#     assert 200 == unlike1.status_code

#----------------------Get likes tests----------------------#

# def test_get_likes(client):
#     #Test getting all liked posts for user 1
#     get_likes = client.post("/post/like/1/getall")
#     assert 200 == get_likes.status_code

#----------------------Get content tests----------------------#


def test_get_all_content(client):
    """Method for testing that we get all posts when called"""
    login_data = {
    'username': 'Lukas',
    'password': '1234'
    }
    user1 = client.post("/user/login", json = login_data)
    assert 200 == user1.status_code
    valid_token = json.loads(user1.text)['token']
    
    get_all = client.get("/posts/getall/1", headers = {'Authorization' : 'Bearer ' + valid_token})
    
    assert 200 == get_all.status_code

#----------------------Get comments tests----------------------#

def test_get_comments(client):
    """Method for testing getting comments of a post"""
    login_data = {
    'username': 'Lukas',
    'password': '1234'
    }
    user1 = client.post("/user/login", json = login_data)
    assert 200 == user1.status_code
    valid_token = json.loads(user1.text)['token']

    get_comments = client.get('/post/1/get/comments', headers = {'Authorization' : 'Bearer ' + valid_token})

#----------------------Test becoming friends and removing friends ----------------------#

def test_friends(client):
    """Method for testing the friends relationship"""
    login_data = {
    'username': 'Lukas',
    'password': '1234'
    }
    user1 = client.post("/user/login", json = login_data)
    assert 200 == user1.status_code
    valid_token = json.loads(user1.text)['token']

    #Test normal friendship
    Lukas_and_Arthur_become_friends = client.post('/user/1/becomefriends/2', headers = {'Authorization' : 'Bearer ' + valid_token})

    assert 200 == Lukas_and_Arthur_become_friends.status_code

    #Test two users becoming friends with eachother agian (remove friendship)
    Arthur_and_Lukas_become_friends = client.post('/user/2/becomefriends/1', headers = {'Authorization' : 'Bearer ' + valid_token})

    assert 200 == Arthur_and_Lukas_become_friends.status_code

    #Test one user trying to become friend with itself
    Lukas_and_Lukas_become_friends = client.post('/user/1/becomefriends/1', headers = {'Authorization' : 'Bearer ' + valid_token})

    assert 400 == Lukas_and_Lukas_become_friends.status_code #Can't be friends with yourself

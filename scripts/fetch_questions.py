import urllib.request
u='http://localhost:8080/api/exams/2/questions'
resp=urllib.request.urlopen(u)
b=resp.read()
print(b[:1600].hex())
print('\n---decoded---')
print(b.decode('utf-8'))

document.addEventListener('DOMContentLoaded', createFormEventListener)
let chatForm;
let chatHistory = document.getElementById("chatHistory")

function createFormEventListener() {
    chatForm = document.getElementById("formChat")
    chatForm.addEventListener("submit", handleFormSubmit)
}

const urlPostChat = "http://localhost:8080/api/chat"

async function handleFormSubmit(event) {
    event.preventDefault();
    try {
        const formData = new FormData(chatForm);
        const plainFormData = Object.fromEntries(formData.entries());
        const userMessage = plainFormData.request; // få fat i selve teksten

        // Send til API
        let response = await postObjectAsJson(urlPostChat, plainFormData);

        // Lav et <p>-element med brugerens besked
        let el = document.createElement("p");
        el.textContent = userMessage;
        el.classList.add("user-message"); // CSS-styling
        chatHistory.appendChild(el);


        // ai svar
        const aiText = await response.text();
        let el2 = document.createElement("p");
        el2.textContent = aiText;
        el.classList.add("ai-message"); // CSS-styling
        chatHistory.appendChild(el2);
        chatHistory.scrollTop = chatHistory.scrollHeight; // scroll


        // Tøm inputfeltet
        document.getElementById("inpChat").value = "";
        document.getElementById("inpChat").focus();


    } catch (error) {
        alert(error.message);
        console.error(error);
    }
}


async function postObjectAsJson(url, object) {
    const objectAsJsonString = JSON.stringify(object)
    console.log(objectAsJsonString)
    const fetchOptions = {
        method: "POST",
        credentials: "include",
        headers: {
            "Content-Type": "application/json",
        },
        body: objectAsJsonString
    }
    const response = await fetch(url, fetchOptions)
    return response

}

# Step 1: Use a Node.js image to build the Vue app
FROM node:20 AS build

# Set the working directory inside the container
WORKDIR /app

# Copy package.json and package-lock.json to install dependencies
COPY package*.json ./

# Install dependencies
RUN npm install

# Copy the rest of the application code
COPY . .

# Build the Vue application
RUN npm run build

## Step 2: Use a lightweight web server to serve the built files
#FROM nginx:alpine
#
## Copy built files from the previous stage to nginx's default directory
#COPY --from=build /app/dist /usr/share/nginx/html
#
## Expose port 80 to the outside world
#EXPOSE 80
#
## Start nginx when the container starts
#CMD ["nginx", "-g", "daemon off;"]
